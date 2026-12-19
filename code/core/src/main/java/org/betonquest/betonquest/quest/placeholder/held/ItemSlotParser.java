package org.betonquest.betonquest.quest.placeholder.held;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.common.function.QuestFunction;
import org.betonquest.betonquest.api.instruction.argument.SimpleArgumentParser;
import org.betonquest.betonquest.api.profile.OnlineProfile;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

/**
 * Parses the slot argument.
 */
class ItemSlotParser implements SimpleArgumentParser<QuestFunction<OnlineProfile, ItemStack>> {

    @Override
    public QuestFunction<OnlineProfile, ItemStack> apply(final String string) throws QuestException {
        try {
            final int index = (int) Double.parseDouble(string);
            return profile -> profile.getPlayer().getInventory().getItem(index);
        } catch (final NumberFormatException e) {
            try {
                final EquipmentSlot equipmentSlot = EquipmentSlot.valueOf(string.toUpperCase());
                return profile -> profile.getPlayer().getInventory().getItem(equipmentSlot);
            } catch (final IllegalArgumentException ex) {
                throw new QuestException("Invalid (equipment) slot: " + string);
            }
        }
    }
}
