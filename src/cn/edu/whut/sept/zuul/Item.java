package cn.edu.whut.sept.zuul;

import java.util.Objects;

/**
 * 表示放在房间中的一件物品。
 *
 * @param name 物品名称
 * @param description 物品描述
 * @param weightGrams 以克为单位的重量，可以为零
 */
public record Item(String name, String description, int weightGrams) {
    /**
     * 创建物品并检查名称、描述和重量。
     *
     * @param name 物品名称
     * @param description 物品描述
     * @param weightGrams 以克为单位的重量
     * @throws NullPointerException 名称或描述为空引用
     * @throws IllegalArgumentException 重量为负数
     */
    public Item {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(description, "description");
        if (weightGrams < 0) {
            throw new IllegalArgumentException("Item weight must be non-negative.");
        }
    }

    /**
     * 生成房间物品列表中的一条物品说明。
     *
     * @return 包含名称、描述和重量的文字
     */
    String formatForDisplay() {
        return name + ": " + description + " (" + weightGrams + " g)";
    }
}
