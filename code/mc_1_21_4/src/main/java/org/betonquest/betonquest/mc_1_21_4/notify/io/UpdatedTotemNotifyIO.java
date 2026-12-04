package org.betonquest.betonquest.mc_1_21_4.notify.io;

import net.kyori.adventure.text.Component;
import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.config.quest.QuestPackage;
import org.betonquest.betonquest.api.instruction.Argument;
import org.betonquest.betonquest.api.profile.OnlineProfile;
import org.betonquest.betonquest.api.profile.Profile;
import org.betonquest.betonquest.api.service.placeholder.PlaceholderManager;
import org.betonquest.betonquest.lib.instruction.argument.DefaultArgument;
import org.betonquest.betonquest.notify.NotifyIO;
import org.bukkit.EntityEffect;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

/**
 * Shows a totem of undying animation with a "itemModel" or a "customModelData".
 */
public class UpdatedTotemNotifyIO extends NotifyIO {

    /**
     * The totems item model.
     * It instructs the game client to display a different model or texture when the totem is shown.
     */
    @Nullable
    private final Argument<NamespacedKey> itemModel;

    /**
     * The totems customModelData.
     * It instructs the game client to display a different model or texture when the totem is shown.
     */
    private final Argument<Number> customModelData;

    /**
     * Creates a new UpdatedTotemNotifyIO instance based on the user's instruction string.
     *
     * @param placeholderManager the {@link PlaceholderManager} to create and resolve placeholders
     * @param pack               the related {@link QuestPackage}
     * @param data               map with user instructions.
     * @throws QuestException if the user's input couldn't be parsed.
     */
    public UpdatedTotemNotifyIO(final PlaceholderManager placeholderManager, @Nullable final QuestPackage pack, final Map<String, String> data) throws QuestException {
        super(placeholderManager, pack, data);
        itemModel = data.containsKey("itemmodel") ? new DefaultArgument<>(placeholderManager, pack, data.getOrDefault("itemmodel", ""),
                input -> {
                    final NamespacedKey key = NamespacedKey.fromString(input);
                    if (key == null) {
                        throw new QuestException("The item-model '%s' could not be parsed".formatted(input));
                    }
                    return key;
                }, true, true) : null;
        customModelData = getNumberData("custommodeldata", 0);
    }

    @Override
    protected void notifyPlayer(final Component message, final OnlineProfile onlineProfile) throws QuestException {
        final Player player = onlineProfile.getPlayer();
        sendOffhandPacket(player, buildFakeTotem(onlineProfile));
        playSilentTotemEffect(player);
        sendOffhandPacket(player, player.getInventory().getItemInOffHand());
    }

    private ItemStack buildFakeTotem(final Profile profile) throws QuestException {
        final ItemStack fakeTotem = new ItemStack(Material.TOTEM_OF_UNDYING);
        if (itemModel != null) {
            final NamespacedKey itemModel = this.itemModel.getValue(profile);
            fakeTotem.editMeta(meta -> meta.setItemModel(itemModel));
        }
        final int customModelData = this.customModelData.getValue(profile).intValue();
        fakeTotem.editMeta(meta -> meta.setCustomModelData(customModelData));
        return fakeTotem;
    }

    private void sendOffhandPacket(final Player player, final ItemStack offHandItem) {
        player.sendEquipmentChange(player, EquipmentSlot.OFF_HAND, offHandItem);
    }

    private void playSilentTotemEffect(final Player player) {
        player.sendEntityEffect(EntityEffect.PROTECTED_FROM_DEATH, player);
        player.stopSound(Sound.ITEM_TOTEM_USE, SoundCategory.PLAYERS);
    }
}
