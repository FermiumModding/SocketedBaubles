package socketedbaubles.common;

import baubles.api.BaubleType;
import baubles.api.BaublesApi;
import baubles.api.IBauble;
import baubles.api.cap.BaublesCapabilities;
import baubles.api.cap.IBaublesItemHandler;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import javax.annotation.Nullable;
import java.util.HashSet;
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

    @Nullable
    public static BaubleType getBaubleType(ItemStack stack) {
        IBauble bauble = getBauble(stack);
        return bauble == null ? null : bauble.getBaubleType(stack);
    }

    public static boolean isBauble(Item item) {
        if(item instanceof IBauble) return true;
        return getBauble(new ItemStack(item)) != null;
    }

    public static Set<ItemStack> getEquippedBaubles(EntityPlayer player, Predicate<ItemStack> filter) {
        Set<ItemStack> set = new HashSet<>();
        IBaublesItemHandler handler = BaublesApi.getBaublesHandler(player);
        if(handler == null) return set;
        for(int i = 0; i < handler.getSlots(); i++) {
            ItemStack stack = handler.getStackInSlot(i);
            if(!stack.isEmpty() && filter.test(stack)) set.add(stack);
        }
        return set;
    }
}