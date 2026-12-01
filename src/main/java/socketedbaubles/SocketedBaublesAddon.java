package socketedbaubles;

import socketed.api.ISocketedAddon;
import socketed.api.util.SocketedUtil;
import socketedbaubles.common.BaublesUtil;
import socketedbaubles.common.compat.BaublesCompat;
import socketedbaubles.common.slot.BaublesSlotTypes;
import socketedbaubles.forge.config.ForgeConfig;

public class SocketedBaublesAddon implements ISocketedAddon {

    public static final String BAUBLE_ITEM_TYPE = "BAUBLE";

    @Override
    public String getModId() {
        return SocketedBaublesCommon.MODID;
    }

    @Override
    public void registerTypes() {
        BaublesCompat.init();
        SocketedUtil.registerSlotTypes(BaublesSlotTypes.class, SocketedBaublesCommon.MODID);
    }

    @Override
    public void registerDefaults() {
        SocketedUtil.registerForcedItemType(BAUBLE_ITEM_TYPE, BaublesUtil::isBauble, ForgeConfig.baubleSocketRolls);
    }
}