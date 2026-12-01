package socketedbaubles.common;

import baubles.api.BaubleType;
import baubles.api.BaublesApi;
import baubles.api.IBauble;
import baubles.api.cap.BaublesCapabilities;
import baubles.api.cap.IBaublesItemHandler;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import socketedbaubles.common.compat.BaublesCompat;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

public abstract class BaublesUtil {

    @Nullable
    public static IBauble getBauble(ItemStack stack) {
        if(stack.isEmpty()) return null;
        IBauble bauble = stack.getCapability(BaublesCapabilities.CAPABILITY_ITEM_BAUBLE, null);
        if(bauble == null && stack.getItem() instanceof IBauble) bauble = (IBauble)stack.getItem();
        return bauble;
    }

    /**
     * @return the standard bauble types of the stack, most important first
     * Empty if the stack is not a bauble, or if it only has custom types added by a Baubles fork
     */
    public static List<BaubleType> getBaubleTypes(ItemStack stack) {
        IBauble bauble = getBauble(stack);
        return bauble == null ? Collections.emptyList() : BaublesCompat.getBaubleTypes(bauble, stack);
    }

    public static boolean isBauble(ItemStack stack) {
        return getBauble(stack) != null;
    }

    public static boolean isBauble(Item item) {
        if(item instanceof IBauble) return true;
        return isBauble(new ItemStack(item));
    }

    @Nullable
    public static IBaublesItemHandler getBaublesHandler(EntityPlayer player) {
        return BaublesApi.getBaublesHandler(player);
    }

    public static int getSlotCount(IBaublesItemHandler handler) {
        return BaublesCompat.getSlotCount(handler);
    }

    public static ItemStack getStackInSlot(IBaublesItemHandler handler, int slot) {
        return BaublesCompat.getStackInSlot(handler, slot);
    }

    public static Set<ItemStack> getEquippedBaubles(EntityPlayer player, Predicate<ItemStack> filter) {
        Set<ItemStack> set = new HashSet<>();
        IBaublesItemHandler handler = getBaublesHandler(player);
        if(handler == null) return set;
        int slots = getSlotCount(handler);
        for(int i = 0; i < slots; i++) {
            ItemStack stack = getStackInSlot(handler, i);
            if(!stack.isEmpty() && filter.test(stack)) set.add(stack);
        }
        return set;
    }
}