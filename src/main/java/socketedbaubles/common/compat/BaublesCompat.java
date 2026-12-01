package socketedbaubles.common.compat;

import baubles.api.BaubleType;
import baubles.api.IBauble;
import baubles.api.cap.IBaublesItemHandler;
import net.minecraft.item.ItemStack;
import socketedbaubles.SocketedBaublesCommon;

import javax.annotation.Nullable;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class BaublesCompat {

    public static final BaublesFork FORK = BaublesFork.detect();

    //Bubbles, BubblesEX: IBaubleType IBauble#getType(ItemStack)
    @Nullable
    private static final MethodHandle IBAUBLE_GET_TYPE;
    //BaublesEX: List<BaubleTypeEx> IBauble#getTypes(ItemStack)
    @Nullable
    private static final MethodHandle IBAUBLE_GET_TYPES;
    //BaublesEX: String BaubleTypeEx#getName()
    @Nullable
    private static final MethodHandle TYPE_EX_GET_NAME;
    //BubblesEX: ItemStack[] IBaublesItemHandler#getStacks()
    @Nullable
    private static final MethodHandle HANDLER_GET_STACKS;

    private static boolean warnedTypeFailure = false;

    static {
        MethodHandle getType = null;
        MethodHandle getTypes = null;
        MethodHandle getName = null;
        MethodHandle getStacks = null;
        MethodHandles.Lookup lookup = MethodHandles.publicLookup();
        try {
            switch(FORK) {
                case BUBBLES_EX:
                    getStacks = lookup.findVirtual(IBaublesItemHandler.class, "getStacks", MethodType.methodType(ItemStack[].class));
                    //Fall through, BubblesEX also has the Bubbles type api
                case BUBBLES:
                    getType = lookup.findVirtual(IBauble.class, "getType", MethodType.methodType(Class.forName("baubles.api.IBaubleType"), ItemStack.class))
                            .asType(MethodType.methodType(Object.class, IBauble.class, ItemStack.class));
                    break;
                case BAUBLES_EX:
                    getTypes = lookup.findVirtual(IBauble.class, "getTypes", MethodType.methodType(List.class, ItemStack.class));
                    getName = lookup.findVirtual(Class.forName("baubles.api.BaubleTypeEx"), "getName", MethodType.methodType(String.class))
                            .asType(MethodType.methodType(String.class, Object.class));
                    break;
                default:
                    break;
            }
            SocketedBaublesCommon.LOGGER.info("Detected bauble mod: {}", FORK.getDisplayName());
        }
        catch(ReflectiveOperationException e) {
            //The fork changed its api, fall back to the original Baubles api which every fork still provides
            getType = null;
            getTypes = null;
            getName = null;
            getStacks = null;
            SocketedBaublesCommon.LOGGER.error("Detected bauble mod {} but failed to hook its api, falling back to original Baubles behavior", FORK.getDisplayName(), e);
        }
        IBAUBLE_GET_TYPE = getType;
        IBAUBLE_GET_TYPES = getTypes;
        TYPE_EX_GET_NAME = getName;
        HANDLER_GET_STACKS = getStacks;
    }

    private BaublesCompat() {}

    public static void init() {}

    /**
     * @return the standard bauble types of the given bauble, most important first
     * Empty if the bauble only has custom types added by a fork
     */
    public static List<BaubleType> getBaubleTypes(IBauble bauble, ItemStack stack) {
        try {
            if(IBAUBLE_GET_TYPE != null) {
                Object type = (Object)IBAUBLE_GET_TYPE.invokeExact(bauble, stack);
                return type instanceof BaubleType ? Collections.singletonList((BaubleType)type) : Collections.emptyList();
            }
            if(IBAUBLE_GET_TYPES != null && TYPE_EX_GET_NAME != null) {
                List<?> types = (List<?>)IBAUBLE_GET_TYPES.invokeExact(bauble, stack);
                if(types == null || types.isEmpty()) return Collections.emptyList();
                List<BaubleType> result = new ArrayList<>(types.size());
                for(Object typeEx : types) {
                    if(typeEx == null) continue;
                    BaubleType type = fromName((String)TYPE_EX_GET_NAME.invokeExact(typeEx));
                    if(type != null && !result.contains(type)) result.add(type);
                }
                return result;
            }
            BaubleType type = bauble.getBaubleType(stack);
            return type == null ? Collections.emptyList() : Collections.singletonList(type);
        }
        catch(RuntimeException e) {
            if(!warnedTypeFailure) {
                warnedTypeFailure = true;
                SocketedBaublesCommon.LOGGER.warn("Failed to get the bauble type of {}, further failures will not be logged", stack, e);
            }
            return Collections.emptyList();
        }
        catch(Error e) {
            throw e;
        }
        catch(Throwable t) {
            throw new RuntimeException(t);
        }
    }

    /**
     * @return the amount of slots to iterate for getStackInSlot, which may include empty or removed slots
     */
    public static int getSlotCount(IBaublesItemHandler handler) {
        if(HANDLER_GET_STACKS != null) {
            ItemStack[] stacks = getRawStacks(handler);
            return stacks == null ? 0 : stacks.length;
        }
        return handler.getSlots();
    }

    /**
     * @return the stack in the given slot, with indexes that stay stable while the player uses the baubles GUI
     */
    public static ItemStack getStackInSlot(IBaublesItemHandler handler, int slot) {
        if(HANDLER_GET_STACKS != null) {
            ItemStack[] stacks = getRawStacks(handler);
            if(stacks == null || slot < 0 || slot >= stacks.length || stacks[slot] == null) return ItemStack.EMPTY;
            return stacks[slot];
        }
        return handler.getStackInSlot(slot);
    }

    @Nullable
    private static ItemStack[] getRawStacks(IBaublesItemHandler handler) {
        try {
            return (ItemStack[])HANDLER_GET_STACKS.invokeExact(handler);
        }
        catch(RuntimeException | Error e) {
            throw e;
        }
        catch(Throwable t) {
            throw new RuntimeException(t);
        }
    }

    @Nullable
    private static BaubleType fromName(@Nullable String name) {
        if(name == null) return null;
        for(BaubleType type : BaubleType.values()) {
            if(type.name().equalsIgnoreCase(name)) return type;
        }
        return null;
    }
}