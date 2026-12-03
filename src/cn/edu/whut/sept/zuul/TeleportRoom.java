package cn.edu.whut.sept.zuul;

import java.util.List;
import java.util.Objects;
import java.util.random.RandomGenerator;

/**
 * 玩家进入时会从候选房间中随机选择一个落点的传送房间。
 */
final class TeleportRoom extends Room {
    /** 可到达的房间。 */
    private final List<Room> destinations;

    /** 用于选择落点的随机数生成器。 */
    private final RandomGenerator random;

    /**
     * 创建传送房间并保存可选落点。
     *
     * @param description 传送房间的描述
     * @param destinations 可到达的房间列表
     * @param random 用于选择落点的随机数生成器
     * @throws IllegalArgumentException 没有可选落点
     * @throws NullPointerException 落点列表、列表中的房间或随机数生成器为空引用
     */
    TeleportRoom(String description, List<Room> destinations, RandomGenerator random) {
        super(description);
        this.destinations = List.copyOf(destinations);
        if (this.destinations.isEmpty()) {
            throw new IllegalArgumentException("A portal needs at least one destination.");
        }
        this.random = Objects.requireNonNull(random, "random");
    }

    @Override
    Room resolveArrival() {
        return destinations.get(random.nextInt(destinations.size()));
    }
}
