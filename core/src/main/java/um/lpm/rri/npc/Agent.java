package um.lpm.rri.npc;

import com.badlogic.gdx.utils.FloatArray;

/** En krogec: premikajoči se NPC ali mirujoča ovira. */
public class Agent {
    public final Kind kind;
    public float x;
    public float y;
    public float targetX;
    public float targetY;
    public float speed;
    /** Koliko prostora zahteva od drugih. Večja ovira, močnejši odboj. */
    public float padding;
    /** Sled vodje, pari (x, y). */
    public final FloatArray trail = new FloatArray(96);

    float steerAngle;
    float steerMag;

    public Agent(Kind kind) {
        this.kind = kind;
    }
}
