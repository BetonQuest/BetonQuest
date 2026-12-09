package org.betonquest.betonquest.kernel.processor.quest;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.bukkit.event.npc.NpcInteractEvent;
import org.betonquest.betonquest.api.bukkit.event.npc.NpcVisibilityUpdateEvent;
import org.betonquest.betonquest.api.config.ConfigAccessor;
import org.betonquest.betonquest.api.config.Localizations;
import org.betonquest.betonquest.api.config.quest.QuestPackage;
import org.betonquest.betonquest.api.identifier.ConversationIdentifier;
import org.betonquest.betonquest.api.identifier.IdentifierFactory;
import org.betonquest.betonquest.api.identifier.NpcIdentifier;
import org.betonquest.betonquest.api.logger.BetonQuestLogger;
import org.betonquest.betonquest.api.logger.BetonQuestLoggerFactory;
import org.betonquest.betonquest.api.profile.OnlineProfile;
import org.betonquest.betonquest.api.profile.Profile;
import org.betonquest.betonquest.api.profile.ProfileProvider;
import org.betonquest.betonquest.api.quest.npc.DefaultNpcHider;
import org.betonquest.betonquest.api.quest.npc.Npc;
import org.betonquest.betonquest.api.quest.npc.NpcConversation;
import org.betonquest.betonquest.api.quest.npc.NpcWrapper;
import org.betonquest.betonquest.api.service.action.ActionManager;
import org.betonquest.betonquest.api.service.condition.ConditionManager;
import org.betonquest.betonquest.api.service.identifier.Identifiers;
import org.betonquest.betonquest.api.service.instruction.Instructions;
import org.betonquest.betonquest.api.service.npc.NpcManager;
import org.betonquest.betonquest.conversation.CombatTagger;
import org.betonquest.betonquest.database.Saver;
import org.betonquest.betonquest.kernel.processor.TypedQuestProcessor;
import org.betonquest.betonquest.kernel.processor.feature.ConversationProcessor;
import org.betonquest.betonquest.kernel.processor.feature.ConversationStarter;
import org.betonquest.betonquest.kernel.registry.quest.NpcTypeRegistry;
import org.betonquest.betonquest.lib.profile.ProfileKeyMap;
import org.betonquest.betonquest.quest.action.IngameNotificationSender;
import org.betonquest.betonquest.quest.action.NotificationLevel;
import org.betonquest.betonquest.quest.objective.interact.Interaction;
import org.betonquest.betonquest.kernel.scheduler.SchedulerProvider;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Stores Npcs and starts Npc conversations.
 */
@SuppressWarnings("PMD.CouplingBetweenObjects")
public class NpcProcessor extends TypedQuestProcessor<NpcIdentifier, NpcWrapper<?>> implements NpcManager {

    /**
     * The section in which the assignments from Npcs to conversations are stored.
     */
    private static final String NPC_SECTION = "npc_conversations";

    /**
     * The {@link BetonQuestLoggerFactory} to use for creating {@link BetonQuestLogger} instances.
     */
    private final BetonQuestLoggerFactory loggerFactory;

    /**
     * The {@link Localizations} instance.
     */
    private final Localizations localizations;

    /**
     * The {@link IdentifierFactory} to create {@link ConversationIdentifier}s.
     */
    private final IdentifierFactory<ConversationIdentifier> conversationIdentifierFactory;

    /**
     * Stores the last time the profile interacted with an NPC.
     */
    private final Map<Profile, Long> npcInteractionLimiter;

    /**
     * Stores the conversations assigned to NPCs via the configuration.
     * The key could either be a Npcs name or its ID, depending on the configuration.
     */
    private final Map<NpcIdentifier, ConversationIdentifier> assignedConversations = new HashMap<>();

    /**
     * Hider for Npcs.
     */
    private final DefaultNpcHider npcHider;

    /**
     * The action manager.
     */
    private final ActionManager actionManager;

    /**
     * The condition manager.
     */
    private final ConditionManager conditionManager;

    /**
     * The sender for busy notifications.
     */
    private final IngameNotificationSender busySender;

    /**
     * Starts conversations with Npcs.
     */
    private final ConversationStarter convStarter;

    /**
     * The config accessor.
     */
    private final ConfigAccessor configAccessor;

    /**
     * The profile provider.
     */
    private final ProfileProvider profileProvider;

    /**
     * The saver to save data.
     */
    private final Saver saver;

    /**
     * The conversation processor.
     */
    private final ConversationProcessor conversationProcessor;

    /**
     * The scheduler provider to schedule region-aware tasks.
     */
    private final SchedulerProvider schedulerProvider;

    /**
     * The identifiers registry.
     */
    private final Identifiers identifiers;

    /**
     * The minimum time between two interactions with an NPC.
     */
    private int interactionLimit;

    /**
     * If left-click interactions should also trigger conversation starts.
     */
    private boolean acceptNpcLeftClick;

    /**
     * Create a new Quest Npc Processor to store them.
     *
     * @param log                           the custom logger for this class
     * @param loggerFactory                 the logger factory used to create logger for the started conversations
     * @param plugin                        the plugin instance
     * @param npcIdentifierFactory          the identifier factory to create {@link NpcIdentifier}s for this type
     * @param conversationIdentifierFactory the identifier factory to create {@link ConversationIdentifier}s for this type
     * @param npcTypeRegistry               the available npc types
     * @param localizations                 the {@link Localizations} instance
     * @param profileProvider               the profile provider instance
     * @param actionManager                 the action manager
     * @param conditionManager              the condition manager
     * @param convStarter                   the starter for Npc conversations
     * @param instructionApi                the instruction api
     * @param identifiers                   the identifiers registry
     * @param saver                         the saver to save data
     * @param configAccessor                the config accessor
     * @param conversationProcessor         the conversation processor
     * @param schedulerProvider             the scheduler provider to schedule region-aware tasks
     */
    @SuppressWarnings("PMD.ExcessiveParameterList")
    public NpcProcessor(final BetonQuestLogger log, final BetonQuestLoggerFactory loggerFactory,
                        final Plugin plugin, final IdentifierFactory<NpcIdentifier> npcIdentifierFactory,
                        final IdentifierFactory<ConversationIdentifier> conversationIdentifierFactory,
                        final NpcTypeRegistry npcTypeRegistry, final Localizations localizations,
                        final ProfileProvider profileProvider, final ActionManager actionManager,
                        final ConditionManager conditionManager, final ConversationStarter convStarter,
                        final Instructions instructionApi, final Identifiers identifiers, final Saver saver,
                        final ConfigAccessor configAccessor, final ConversationProcessor conversationProcessor,
                        final SchedulerProvider schedulerProvider) {
        super(log, npcTypeRegistry, npcIdentifierFactory, instructionApi, "Npc", "npcs");
        this.loggerFactory = loggerFactory;
        this.localizations = localizations;
        this.convStarter = convStarter;
        this.conversationIdentifierFactory = conversationIdentifierFactory;
        this.npcInteractionLimiter = new ProfileKeyMap<>(profileProvider);
        this.actionManager = actionManager;
        this.conditionManager = conditionManager;
        this.configAccessor = configAccessor;
        this.profileProvider = profileProvider;
        this.saver = saver;
        this.conversationProcessor = conversationProcessor;
        this.schedulerProvider = schedulerProvider;
        this.identifiers = identifiers;
        plugin.getServer().getPluginManager().registerEvents(new NpcListener(), plugin);
        this.npcHider = new DefaultNpcHider(loggerFactory.create(DefaultNpcHider.class), this,
                conditionManager, profileProvider, npcTypeRegistry, identifiers, instructionApi, schedulerProvider);
        this.busySender = new IngameNotificationSender(log, localizations, null, "NpcProcessor", NotificationLevel.ERROR, "busy");
    }

    @Override
    public void load(final QuestPackage pack) {
        super.load(pack);
        loadBindings(pack);
        npcHider.load(pack);
    }

    /**
     * Loads the npc references to start the conversation on interaction with them.
     *
     * @param pack the quest package to load the references
     */
    private void loadBindings(final QuestPackage pack) {
        final ConfigurationSection section = pack.getConfig().getConfigurationSection(NPC_SECTION);
        if (section == null) {
            return;
        }
        final String packName = pack.getQuestPath();
        for (final String key : section.getKeys(false)) {
            if (key.contains(" ")) {
                log.warn(pack, "%s name cannot contain spaces: '%s' (in '%s' package).".formatted(NPC_SECTION, key, packName));
            } else if (!section.isString(key)) {
                log.warn(pack, "%s value for key '%s' (in '%s' package) is not a string.".formatted(NPC_SECTION, key, packName));
            } else {
                try {
                    final NpcIdentifier npcID = getIdentifier(pack, key);
                    final ConversationIdentifier conversationID = conversationIdentifierFactory.parseIdentifier(pack, Objects.requireNonNull(section.getString(key)));
                    assignedConversations.put(npcID, conversationID);
                } catch (final QuestException exception) {
                    log.warn(pack, "Error while loading %s for key '%s' (in '%s' package): %s"
                            .formatted(NPC_SECTION, key, packName, exception.getMessage()), exception);
                }
            }
        }
    }

    @Override
    public void clear() {
        super.clear();
        ((NpcTypeRegistry) types).resetIdentifier();
        interactionLimit = configAccessor.getInt("npc.interaction_limit", 500);
        acceptNpcLeftClick = configAccessor.getBoolean("npc.accept_left_click");
        final int updateInterval = configAccessor.getInt("hider.npc_update_interval", 5 * 20);
        npcHider.reload(updateInterval);
    }

    @Override
    protected void postCreation(final NpcIdentifier identifier, final NpcWrapper<?> value) {
        ((NpcTypeRegistry) types).addIdentifier(identifier);
    }

    /**
     * The logic that determines if an NPC interaction starts a conversation.
     *
     * @param profile the player profile who clicked the NPC
     * @param npcIds  the ids to check for conversations
     * @param npc     the npc which was interacted with
     * @return if a conversation is started and the interact event should be cancelled
     */
    public boolean interactLogic(final Profile profile, final Set<NpcIdentifier> npcIds, final Npc<?> npc) {
        if (profile.getOnlineProfile().isEmpty()) {
            return false;
        }
        final OnlineProfile onlineProfile = profile.getOnlineProfile().get();
        if (!onlineProfile.getPlayer().hasPermission("betonquest.conversation")) {
            return false;
        }

        final Long lastClick = npcInteractionLimiter.get(profile);
        final long currentClick = System.currentTimeMillis();
        if (lastClick != null && lastClick + interactionLimit >= currentClick) {
            return false;
        }
        npcInteractionLimiter.put(profile, currentClick);

        return startConversation(onlineProfile, npcIds, npc, onlineProfile);
    }

    @SuppressWarnings("NullAway")
    private boolean startConversation(final OnlineProfile clicker, final Set<NpcIdentifier> identifier, final Npc<?> npc, final OnlineProfile onlineProfile) {
        ConversationIdentifier conversationID = null;
        NpcIdentifier selected = null;
        for (final NpcIdentifier npcID : identifier) {
            conversationID = assignedConversations.get(npcID);
            if (conversationID != null) {
                selected = npcID;
                break;
            }
        }

        if (conversationID == null) {
            log.debug("Profile '%s' clicked Npc '%s' but there is no conversation assigned to it."
                    .formatted(clicker.getProfileName(), identifier));
            return false;
        }

        if (CombatTagger.isTagged(onlineProfile)) {
            busySender.sendNotification(onlineProfile);
            return false;
        }

        log.debug(conversationID.getPackage(), "Profile '%s' clicked Npc '%s' and started conversation '%s'."
                .formatted(clicker.getProfileName(), selected, conversationID));
        final Location center = npc.getLocation().orElseGet(() -> onlineProfile.getPlayer().getLocation());
        convStarter.startConversation(onlineProfile, conversationID, center, null,
                (onlineProfile1, id, center1, run)
                        -> new NpcConversation<>(loggerFactory.create(NpcConversation.class), localizations,
                        onlineProfile1, id, center1, actionManager, conditionManager, conversationProcessor,
                        schedulerProvider, identifiers, saver, run, npc));
        return true;
    }

    /**
     * Gets the NpcHider.
     *
     * @return the active npc hider
     */
    public DefaultNpcHider getNpcHider() {
        return npcHider;
    }

    @Override
    public Npc<?> get(@Nullable final Profile profile, final NpcIdentifier npcIdentifier) throws QuestException {
        return get(npcIdentifier).getNpc(profile);
    }

    @SuppressWarnings("unchecked")
    @Override
    public Set<Npc<?>> getAll(@Nullable final Profile profile, final NpcIdentifier npcIdentifier) throws QuestException {
        final Set<? extends Npc<?>> npcs = get(npcIdentifier).getNpcs(profile);
        return (Set<Npc<?>>) npcs;
    }

    @Override
    public boolean isHidden(final NpcIdentifier npcId, final OnlineProfile profile) {
        return getNpcHider().isHidden(npcId, profile);
    }

    @Override
    public boolean isHidden(final Npc<?> npc, final Player player) {
        return getNpcHider().isHidden(npc, player);
    }

    /**
     * Listener for Conversation starting and Hiding with {@link Npc}s.
     */
    public final class NpcListener implements Listener {

        /**
         * The default Constructor.
         */
        private NpcListener() {
        }

        /**
         * Attempts to start conversations on Npc interactions.
         *
         * @param event the interact event
         */
        @EventHandler(ignoreCancelled = true)
        public void onInteract(final NpcInteractEvent event) {
            if (event.getInteraction() == Interaction.LEFT && !acceptNpcLeftClick) {
                return;
            }
            if (interactLogic(event.getProfile(), event.getNpcIdentifier(), event.getNpc())) {
                event.setCancelled(true);
            }
        }

        /**
         * Applies the visibility on Player join.
         *
         * @param event the event to listen
         */
        @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
        public void onPlayerJoin(final PlayerJoinEvent event) {
            schedulerProvider.runTaskForEntity(event.getPlayer(), () ->
                    npcHider.applyVisibility(profileProvider.getProfile(event.getPlayer())));
        }

        /**
         * Applies the visibility on Extern change Player join.
         *
         * @param event the external change event to listen
         */
        @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
        public void onExternalChange(final NpcVisibilityUpdateEvent event) {
            if (event.getNpc() == null) {
                npcHider.applyVisibility();
                return;
            }
            final Set<NpcIdentifier> identifier = ((NpcTypeRegistry) types).getIdentifier(event.getNpc(), null);
            for (final NpcIdentifier npcID : identifier) {
                npcHider.applyVisibility(npcID);
            }
        }
    }
}
