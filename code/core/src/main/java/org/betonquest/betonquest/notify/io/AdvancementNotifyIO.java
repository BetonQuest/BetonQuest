package org.betonquest.betonquest.notify.io;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.gson.GsonComponentSerializer;
import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.config.quest.QuestPackage;
import org.betonquest.betonquest.api.profile.OnlineProfile;
import org.betonquest.betonquest.api.service.placeholder.PlaceholderManager;
import org.betonquest.betonquest.lib.version.MinecraftVersion;
import org.betonquest.betonquest.notify.NotifyIO;
import org.betonquest.betonquest.kernel.scheduler.SchedulerProvider;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.advancement.Advancement;
import org.bukkit.advancement.AdvancementProgress;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

/**
 * Displays the message as advancement.
 */
@SuppressWarnings("PMD.TooManyMethods")
public class AdvancementNotifyIO extends NotifyIO {

    /**
     * Scheduler provider to start tasks.
     */
    private final SchedulerProvider schedulerProvider;

    /**
     * Advancement frame.
     */
    private final String frame;

    /**
     * Advancement icon.
     */
    private final String icon;

    /**
     * Create a new Advancement Notify IO.
     *
     * @param placeholderManager the {@link PlaceholderManager} to create and resolve placeholders
     * @param pack               the source pack to resolve placeholders
     * @param data               the customization data for notifications
     * @param schedulerProvider  the scheduler provider to start tasks
     * @throws QuestException when data could not be parsed
     */
    public AdvancementNotifyIO(final PlaceholderManager placeholderManager, @Nullable final QuestPackage pack,
                               final Map<String, String> data,
                               final SchedulerProvider schedulerProvider) throws QuestException {
        super(placeholderManager, pack, data);
        this.schedulerProvider = schedulerProvider;
        frame = data.getOrDefault("frame", "challenge").toLowerCase(Locale.ROOT);
        icon = data.getOrDefault("icon", "minecraft:map").toLowerCase(Locale.ROOT);
    }

    private void notifyPlayerObject(final JsonElement message, final OnlineProfile onlineProfile) throws QuestException {
        final UUID uuid = UUID.randomUUID();
        final NamespacedKey rootKey = new NamespacedKey("betonquest", "notify/" + uuid + "-root");
        final NamespacedKey key = new NamespacedKey("betonquest", "notify/" + uuid + "-message");
        final Player player = onlineProfile.getPlayer();
        loadAdvancementSync(message, rootKey, key, player);

        schedulerProvider.runTaskForEntity(player, () -> grant(key, player));
        schedulerProvider.runTaskForEntity(player, () -> {
            revoke(key, player);
            remove(key);
            remove(rootKey);
        }, () -> { }, 10);
    }

    @Override
    protected void notifyPlayer(final Component message, final OnlineProfile onlineProfile) throws QuestException {
        notifyPlayerObject(GsonComponentSerializer.gson().serializeToTree(message), onlineProfile);
    }

    @SuppressWarnings("deprecation")
    private void loadAdvancement(final JsonElement message, final NamespacedKey rootKey, final NamespacedKey key) throws QuestException {
        final String advancementRoot = generateJson(null, null);
        final String advancement = generateJson(message, rootKey);
        try {
            Bukkit.getUnsafe().loadAdvancement(rootKey, advancementRoot);
            Bukkit.getUnsafe().loadAdvancement(key, advancement);
        } catch (final JsonParseException e) {
            throw new QuestException("Could not parse Advancement due to json parse error: %s".formatted(e.getMessage()), e);
        }
    }

    private void loadAdvancementSync(final JsonElement message, final NamespacedKey rootKey, final NamespacedKey key,
                                     final Player player) throws QuestException {
        if (schedulerProvider.isOwnedByCurrentRegion(player)) {
            loadAdvancement(message, rootKey, key);
            return;
        }
        final CompletableFuture<QuestException> future = schedulerProvider.callSyncForEntity(player, () -> {
            try {
                loadAdvancement(message, rootKey, key);
                return null;
            } catch (final QuestException e) {
                return e;
            }
        });
        try {
            final QuestException exception = future.get();
            if (exception != null) {
                throw exception;
            }
        } catch (InterruptedException | ExecutionException e) {
            throw new QuestException("Could not load Advancement: %s".formatted(e.getMessage()), e);
        }
    }

    @SuppressWarnings("deprecation")
    private void remove(final NamespacedKey key) {
        schedulerProvider.runTask(() -> Bukkit.getUnsafe().removeAdvancement(key));
    }

    private void grant(final NamespacedKey key, final Player player) {
        final Advancement advancement = Bukkit.getAdvancement(key);
        if (advancement != null) {
            final AdvancementProgress progress = player.getAdvancementProgress(advancement);
            if (!progress.isDone()) {
                for (final String criteria : progress.getRemainingCriteria()) {
                    progress.awardCriteria(criteria);
                }
            }
        }
    }

    private void revoke(final NamespacedKey key, final Player player) {
        final Advancement advancement = Bukkit.getAdvancement(key);
        if (advancement != null) {
            final AdvancementProgress progress = player.getAdvancementProgress(advancement);
            if (progress.isDone()) {
                for (final String criteria : progress.getRemainingCriteria()) {
                    progress.revokeCriteria(criteria);
                }
            }
        }
    }

    private String generateJson(@Nullable final JsonElement message, @Nullable final NamespacedKey root) {
        final JsonObject json = new JsonObject();
        json.add("criteria", getCriteria());
        if (root != null) {
            json.addProperty("parent", root.toString());
            json.add("display", getDisplay(message));
        }
        return new GsonBuilder().setPrettyPrinting().create().toJson(json);
    }

    private JsonObject getCriteria() {
        final JsonObject criteria = new JsonObject();
        criteria.add("impossible", getTrigger());
        return criteria;
    }

    private JsonObject getTrigger() {
        final JsonObject trigger = new JsonObject();
        trigger.addProperty("trigger", "minecraft:impossible");
        return trigger;
    }

    private JsonObject getDisplay(@Nullable final JsonElement message) {
        final JsonObject display = new JsonObject();
        display.add("icon", getIcon());
        display.add("title", message);
        display.addProperty("description", "");
        display.addProperty("frame", this.frame);
        display.addProperty("announce_to_chat", false);
        display.addProperty("show_toast", true);
        display.addProperty("hidden", true);
        return display;
    }

    private JsonObject getIcon() {
        final JsonObject icon = new JsonObject();
        if (MinecraftVersion.isCompatibleWith("1.20.5")) {
            icon.addProperty("id", this.icon);
        } else {
            icon.addProperty("item", this.icon);
        }
        return icon;
    }
}
