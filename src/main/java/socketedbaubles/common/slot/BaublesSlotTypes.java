package socketedbaubles.common.slot;

import baubles.api.BaubleType;
import baubles.api.IBauble;
import com.google.gson.annotations.SerializedName;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import socketed.api.socket.gem.effect.slot.ISlotType;
import socketed.api.socket.gem.effect.slot.SocketedSlotTypes;
import socketedbaubles.common.BaublesUtil;
import socketedbaubles.common.compat.BaublesCompat;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Set;

/**
 * Slot types for gems socketed in baubles
 * Each specific type matches baubles by their own BaubleType rather than the slot they are worn in
 * as TRINKET baubles can be worn in any slot
 */
public enum BaublesSlotTypes implements ISlotType {

    @SerializedName("BAUBLE")
    BAUBLE(null, "bauble"),
    @SerializedName("AMULET")
    AMULET(BaubleType.AMULET, "amulet"),
    @SerializedName("RING")
    RING(BaubleType.RING, "ring"),
    @SerializedName("BELT")
    BELT(BaubleType.BELT, "belt"),
    @SerializedName("TRINKET")
    TRINKET(BaubleType.TRINKET, "trinket"),
    @SerializedName("BAUBLE_HEAD")
    BAUBLE_HEAD(BaubleType.HEAD, "bauble_head"),
    @SerializedName("BAUBLE_BODY")
    BAUBLE_BODY(BaubleType.BODY, "bauble_body"),
    @SerializedName("CHARM")
    CHARM(BaubleType.CHARM, "charm");

    //Null for the parent BAUBLE type, matching any bauble
    @Nullable
    private final BaubleType baubleType;
    private final String tooltipKey;

    BaublesSlotTypes(@Nullable BaubleType baubleType, String tooltipKey) {
        this.baubleType = baubleType;
        this.tooltipKey = tooltipKey;
    }

    /**
     * Baubles with only custom fork types match just the parent BAUBLE type
     * BaublesEX baubles with multiple types match each of their types
     */
    @Override
    public boolean isStackValid(ItemStack stack) {
        if(this.baubleType == null) return BaublesUtil.isBauble(stack);
        return BaublesUtil.getBaubleTypes(stack).contains(this.baubleType);
    }

    @Override
    public boolean isSlotValid(ISlotType type) {
        if(type == this || type == SocketedSlotTypes.ALL) return true;
        if(type instanceof BaublesSlotTypes) return this == BAUBLE || type == BAUBLE;
        return false;
    }

    @Override
    public Set<ItemStack> getEquippedStacks(EntityPlayer player) {
        return BaublesUtil.getEquippedBaubles(player, this::isStackValid);
    }

    @Override
    public String getTooltipKey() {
        return this.tooltipKey;
    }

    /**
     * @return the specific slot type for the given bauble stack's primary type, BAUBLE if it only has custom fork types,
     * or null if it is not a bauble
     */
    @Nullable
    public static BaublesSlotTypes fromStack(ItemStack stack) {
        IBauble bauble = BaublesUtil.getBauble(stack);
        if(bauble == null) return null;
        List<BaubleType> types = BaublesCompat.getBaubleTypes(bauble, stack);
        if(types.isEmpty()) return BAUBLE;
        BaubleType type = types.get(0);
        for(BaublesSlotTypes slotType : values()) {
            if(slotType.baubleType == type) return slotType;
        }
        return BAUBLE;
    }
}