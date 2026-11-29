package projectnature.content;

import mindustry.type.Item;
import arc.graphics.Color;

/**
 * 物品。
 *
 * @author air-plus
 * @version 1.0.0
 */
public class PNItems {
    /** 全部物品。 */
    public static Item

    silver, iron;

    /** 加载全部物品。 */
    public static void load() {
        silver = new Item("silver", Color.valueOf("c0c0c0")) {{
            hardness = 1;
            cost = 0.5f;
        }};

        iron = new Item("iron", Color.valueOf("c0c0c0")) {{
            hardness = 1;
            cost = 0.7f;
        }};
    }
}
