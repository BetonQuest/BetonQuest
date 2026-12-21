package org.betonquest.betonquest.quest.placeholder.held;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.common.function.QuestFunction;
import org.betonquest.betonquest.api.instruction.argument.SimpleArgumentParser;
import org.betonquest.betonquest.api.instruction.argument.parser.NumberParser;
import org.betonquest.betonquest.api.profile.OnlineProfile;
import org.bukkit.Material;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

import java.util.Locale;
import java.util.Objects;

/**
 * Parses the slot argument.
 */
class ItemSlotParser implements SimpleArgumentParser<QuestFunction<OnlineProfile, ItemStack>> {

    /**
     * Creates an item slot parser that is only available within its package.
     */
    /* package */
    ItemSlotParser() {
    }

    @Override
    public QuestFunction<OnlineProfile, ItemStack> apply(final String string) throws QuestException {
        try {
            final int index = NumberParser.DEFAULT.apply(string).intValue();
            return profile -> {
                final ItemStack item = profile.getPlayer().getInventory().getItem(index);
                return Objects.requireNonNullElseGet(item, () -> new ItemStack(Material.AIR));
            };
        } catch (final QuestException e) {
            try {
                final EquipmentSlot equipmentSlot = EquipmentSlot.valueOf(string.toUpperCase(Locale.ROOT));
                return profile -> profile.getPlayer().getInventory().getItem(equipmentSlot);
            } catch (final IllegalArgumentException ex) {
                ex.addSuppressed(e);
                throw new QuestException("Invalid (equipment) slot: '%s'".formatted(string), ex);
            }
        }
    }
}
