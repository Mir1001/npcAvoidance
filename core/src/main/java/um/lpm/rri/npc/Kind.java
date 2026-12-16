package um.lpm.rri.npc;

import com.badlogic.gdx.graphics.Color;

/** Vrsta krogca. Barva v legendi je ista kot na polju. */
public enum Kind {
    LEADER("Vodja", "vodja", 0.827f, 0.184f, 0.184f, 9f, 20f, true, true),
    FOLLOWER("Sledilec", "sledilec", 0.082f, 0.396f, 0.753f, 7.5f, 18f, true, false),
    NPC("NPC", null, 0.329f, 0.431f, 0.478f, 6.5f, 18f, true, false),
    SMALL("Majhna ovira", "majhna", 0.961f, 0.722f, 0.102f, 12f, 26f, false, false),
    MEDIUM("Srednja ovira", "srednja", 0.000f, 0.510f, 0.459f, 20f, 36f, false, false),
    LARGE("Velika ovira", "velika", 0.416f, 0.106f, 0.604f, 32f, 52f, false, false);

    public final String name;
    /** Kratek napis tik ob krogcu. NPC ga nima, ker jih je preveč. */
    public final String tag;
    public final Color color;
    public final float radius;
    public final float padding;
    public final boolean mobile;
    public final boolean trail;

    Kind(String name, String tag, float r, float g, float b,
         float radius, float padding, boolean mobile, boolean trail) {
        this.name = name;
        this.tag = tag;
        this.color = new Color(r, g, b, 1f);
        this.radius = radius;
        this.padding = padding;
        this.mobile = mobile;
        this.trail = trail;
    }
}
