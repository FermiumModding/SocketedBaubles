package socketedbaubles.common.compat;

public enum BaublesFork {
    BAUBLES("Baubles"),
    BUBBLES("Bubbles"),
    BUBBLES_EX("BubblesEX"),
    BAUBLES_EX("BaublesEX");

    private final String displayName;

    BaublesFork(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return this.displayName;
    }

    static BaublesFork detect() {
        if(classExists("baubles.api.BaubleTypeEx")) return BAUBLES_EX;
        if(classExists("baubles.api.inv.SlotDefinition")) return BUBBLES_EX;
        if(classExists("baubles.api.IBaubleType")) return BUBBLES;
        return BAUBLES;
    }

    private static boolean classExists(String name) {
        try {
            Class.forName(name, false, BaublesFork.class.getClassLoader());
            return true;
        }
        catch(ClassNotFoundException e) {
            return false;
        }
    }
}