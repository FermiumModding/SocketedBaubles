package socketedbaubles.forge.event;

import baubles.api.cap.IBaublesItemHandler;
import com.google.common.collect.MapMaker;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import socketed.api.common.effectscache.EffectsCacheHandler;
import socketed.api.common.effectscache.IEffectsCache;
import socketed.api.common.socketable.ISocketable;
import socketed.api.common.socketable.SocketableHandler;
import socketed.api.socket.gem.effect.GenericGemEffect;
import socketed.api.socket.gem.effect.slot.ISlotType;
import socketed.common.socket.gem.effect.AttributeGemEffect;
import socketedbaubles.SocketedBaublesCommon;
import socketedbaubles.common.BaublesUtil;
import socketedbaubles.common.slot.BaublesSlotTypes;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Baubles has no equipment change event, so bauble slots are compared against the last seen stacks each tick
 * New player entities start with no tracked stacks and so re-equip everything on their first tick
 */
@Mod.EventBusSubscriber(modid = SocketedBaublesCommon.MODID)
public class BaublesEquipmentHandler {

    private static final Map<EntityPlayer, TrackedBauble[]> trackedBaubles = new MapMaker().weakKeys().makeMap();
    private static final List<BaubleSlotKey> slotKeys = new ArrayList<>();

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if(event.phase != TickEvent.Phase.END) return;
        EntityPlayer player = event.player;
        if(player.world.isRemote) return;

        IEffectsCache cache = EffectsCacheHandler.get(player);
        if(cache == null) return;
        IBaublesItemHandler handler = BaublesUtil.getBaublesHandler(player);
        if(handler == null) return;

        int slots = BaublesUtil.getSlotCount(handler);
        TrackedBauble[] tracked = trackedBaubles.get(player);
        if(tracked == null || tracked.length != slots) {
            tracked = resize(player, cache, tracked, slots);
            trackedBaubles.put(player, tracked);
        }

        for(int i = 0; i < slots; i++) {
            ItemStack current = BaublesUtil.getStackInSlot(handler, i);
            TrackedBauble previous = tracked[i];
            ItemStack previousStack = previous == null ? ItemStack.EMPTY : previous.stack;
            if(ItemStack.areItemStacksEqual(previousStack, current)) continue;

            //Durability or other unrelated nbt changes, keep the applied effects
            if(previous != null && previousStack.getItem() == current.getItem() && SocketableHandler.haveSameSockets(previousStack, current)) {
                previous.stack = current.copy();
                continue;
            }

            if(previous != null) previous.unequip(player);
            tracked[i] = current.isEmpty() ? null : TrackedBauble.equip(player, current);
            cache.setSlotEffects(getSlotKey(i), tracked[i] == null ? Collections.emptyList() : tracked[i].cachedEffects);
        }
    }

    private static TrackedBauble[] resize(EntityPlayer player, IEffectsCache cache, TrackedBauble[] tracked, int slots) {
        TrackedBauble[] resized = new TrackedBauble[slots];
        if(tracked == null) return resized;
        for(int i = 0; i < tracked.length; i++) {
            if(i < slots) resized[i] = tracked[i];
            else {
                if(tracked[i] != null) tracked[i].unequip(player);
                cache.setSlotEffects(getSlotKey(i), Collections.emptyList());
            }
        }
        return resized;
    }

    /**
     * Effects are cached per bauble slot index instead of per slot type, as multiple slots share a type (two rings)
     * Identical non-instantiated effects from two baubles are the same objects, so they can't be removed by equality
     */
    private static BaubleSlotKey getSlotKey(int index) {
        while(slotKeys.size() <= index) slotKeys.add(new BaubleSlotKey(slotKeys.size()));
        return slotKeys.get(index);
    }

    private static class TrackedBauble {
        private ItemStack stack;
        private final List<GenericGemEffect> appliedEffects;
        private final List<GenericGemEffect> cachedEffects;

        private TrackedBauble(ItemStack stack, List<GenericGemEffect> appliedEffects, List<GenericGemEffect> cachedEffects) {
            this.stack = stack;
            this.appliedEffects = appliedEffects;
            this.cachedEffects = cachedEffects;
        }

        private static TrackedBauble equip(EntityPlayer player, ItemStack stack) {
            List<GenericGemEffect> applied = new ArrayList<>();
            List<GenericGemEffect> cached = new ArrayList<>();
            ISocketable cap = SocketableHandler.get(stack);
            BaublesSlotTypes slotType = BaublesSlotTypes.fromStack(stack);
            if(cap != null && slotType != null) {
                for(GenericGemEffect effect : cap.getAllActiveEffects(slotType)) {
                    effect.onEquip(player, stack);
                    applied.add(effect);
                    //Attribute effects are handled in onEquip, only non-attribute effects are cached in the player effects cache
                    if(!(effect instanceof AttributeGemEffect)) cached.add(effect);
                }
            }
            return new TrackedBauble(stack.copy(), applied, cached);
        }

        private void unequip(EntityPlayer player) {
            for(GenericGemEffect effect : this.appliedEffects) {
                effect.onUnequip(player, this.stack);
            }
        }
    }

    private static class BaubleSlotKey implements ISlotType {
        private final int index;

        private BaubleSlotKey(int index) {
            this.index = index;
        }

        @Override
        public boolean isStackValid(ItemStack stack) {
            return BaublesSlotTypes.BAUBLE.isStackValid(stack);
        }

        @Override
        public boolean isSlotValid(ISlotType type) {
            return BaublesSlotTypes.BAUBLE.isSlotValid(type);
        }

        @Override
        public Set<ItemStack> getEquippedStacks(EntityPlayer player) {
            IBaublesItemHandler handler = BaublesUtil.getBaublesHandler(player);
            if(handler == null || this.index >= BaublesUtil.getSlotCount(handler)) return Collections.emptySet();
            return Collections.singleton(BaublesUtil.getStackInSlot(handler, this.index));
        }

        @Override
        public String getTooltipKey() {
            return BaublesSlotTypes.BAUBLE.getTooltipKey();
        }
    }
}