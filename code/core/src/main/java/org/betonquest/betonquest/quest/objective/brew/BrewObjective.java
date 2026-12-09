package org.betonquest.betonquest.quest.objective.brew;

import org.betonquest.betonquest.api.CountingObjective;
import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.instruction.Argument;
import org.betonquest.betonquest.api.instruction.type.ItemWrapper;
import org.betonquest.betonquest.api.item.QuestItem;
import org.betonquest.betonquest.api.profile.OnlineProfile;
import org.betonquest.betonquest.api.profile.Profile;
import org.betonquest.betonquest.api.profile.ProfileProvider;
import org.betonquest.betonquest.api.quest.objective.service.ObjectiveService;
import org.betonquest.betonquest.kernel.scheduler.SchedulerProvider;
import org.betonquest.betonquest.lib.profile.ProfileValueMap;
import org.bukkit.Location;
import org.bukkit.block.BrewingStand;
import org.bukkit.event.inventory.BrewEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Requires the player to manually brew a potion.
 */
public class BrewObjective extends CountingObjective {

    /**
     * The scheduler provider to schedule the inventory check with.
     */
    private final SchedulerProvider schedulerProvider;

    /**
     * The potion item to brew.
     */
    private final Argument<ItemWrapper> potion;

    /**
     * The required brewing ingredient.
     */
    @Nullable
    private final Argument<ItemWrapper> ingredient;

    /**
     * A cache of brewing stands and their owners.
     */
    private final Map<Location, Profile> locations;

    /**
     * The target amount of potions to brew.
     *
     * @param service           the objective service
     * @param targetAmount      the target amount of potions to brew
     * @param schedulerProvider the scheduler provider to schedule the inventory check with
     * @param profileProvider   the profile provider to get the profile of the player
     * @param potion            the potion item to brew
     * @param ingredient        the brewing ingredient, if one is required
     * @throws QuestException if there is an error in the instruction
     */
    public BrewObjective(final ObjectiveService service, final Argument<Number> targetAmount, final SchedulerProvider schedulerProvider,
                         final ProfileProvider profileProvider, final Argument<ItemWrapper> potion,
                         @Nullable final Argument<ItemWrapper> ingredient) throws QuestException {
        super(service, targetAmount, "objective.potions_to_brew");
        this.schedulerProvider = schedulerProvider;
        this.potion = potion;
        this.ingredient = ingredient;
        this.locations = new ProfileValueMap<>(profileProvider);
    }

    /**
     * Checks if the player put an ingredient into the brewing stand.
     *
     * @param event         the event that triggered this method
     * @param onlineProfile the profile of the player that put the ingredient
     */
    public void onIngredientPut(final InventoryClickEvent event, final OnlineProfile onlineProfile) {
        final Inventory topInventory = event.getView().getTopInventory();
        if (event.getRawSlot() < 0 || topInventory.getType() != InventoryType.BREWING) {
            return;
        }

        final ItemStack[] contentBefore = topInventory.getContents();
        schedulerProvider.runTaskForEntity(onlineProfile.getPlayer(), () -> {
            final ItemStack[] contentAfter = topInventory.getContents();
            if (itemsAdded(contentBefore, contentAfter)) {
                final BrewingStand brewingStand = (BrewingStand) topInventory.getHolder();
                if (brewingStand != null) {
                    locations.put(brewingStand.getLocation(), onlineProfile);
                }
            }
        });
    }

    @SuppressWarnings("PMD.UseVarargs")
    private boolean itemsAdded(final ItemStack[] contentBefore, final ItemStack[] contentAfter) {
        for (int i = 0; i < contentBefore.length; i++) {
            final ItemStack after = contentAfter[i];
            if (after != null && !after.getType().isAir()) {
                final ItemStack before = contentBefore[i];
                if (before == null || !before.isSimilar(after) || before.getAmount() < after.getAmount()) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Checks who put the ingredient into the brewing stand and if it was a valid.
     *
     * @param event the event that triggered this method
     * @throws QuestException if argument resolving for the profile fails
     */
    public void onBrew(final BrewEvent event) throws QuestException {
        final Profile profile = locations.remove(event.getBlock().getLocation());
        if (profile == null || !getService().containsProfile(profile) || !getService().checkConditions(profile)) {
            return;
        }

        if (ingredient != null && !ingredient.getValue(profile).matches(event.getContents().getIngredient(), profile)) {
            return;
        }

        onBrew(event, profile);
    }

    private void onBrew(final BrewEvent event, final Profile profile) throws QuestException {
        final QuestItem potion = this.potion.getValue(profile).getItem(profile);
        final List<ItemStack> results = event.getResults();
        final ItemStack[] currentContents = event.getContents().getStorageContents();

        int progress = 0;
        for (int index = 0; index < Math.min(results.size(), 3); index++) {
            if (!Objects.equals(results.get(index), currentContents[index])
                    && potion.matches(results.get(index))) {
                progress++;
            }
        }

        if (progress > 0) {
            getCountingData(profile).progress(progress);
            final boolean completed = completeIfDoneOrNotify(profile);
            if (completed) {
                final Set<Location> removals = locations.entrySet().stream()
                        .filter(location -> profile.equals(location.getValue()))
                        .map(Map.Entry::getKey)
                        .collect(Collectors.toSet());
                removals.forEach(locations::remove);
            }
        }
    }
}
