package il.ac.tau.cs.software1.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

import il.ac.tau.cs.software1.components.IComponent;
import il.ac.tau.cs.software1.components.ImageComponent;
import il.ac.tau.cs.software1.inventory.Inventory;
import il.ac.tau.cs.software1.inventory.InventoryComponent;
import il.ac.tau.cs.software1.math.Vector2;
import il.ac.tau.cs.software1.pacman.PacmanBonus;
import il.ac.tau.cs.software1.pacman.PacmanBonusCherry;
import il.ac.tau.cs.software1.pacman.PacmanBonusDot;
import il.ac.tau.cs.software1.pacman.PacmanGameObject;
import il.ac.tau.cs.software1.pacman.PacmanGridComponent;
import il.ac.tau.cs.software1.pacman.PacmanObstacle;
import il.ac.tau.cs.software1.pacman.PacmanPlayer;

/*
 * Additional tests for Part C (Questions 11 - 13).
 */
class PartCExtraTest {

    private static class DummyObject extends GameObject {
        @Override
        public void update() {
        }
    }

    private interface ITaggableComponent extends IComponent {
    }

    private static class BaseComponent implements IComponent {
    }

    private static class SubComponent extends BaseComponent implements ITaggableComponent {
    }

    @Test
    void q11_multipleComponentsOfSameTypeReturnsFirst() {
        GameObject obj = new DummyObject();
        ImageComponent first = new ImageComponent("first");
        ImageComponent second = new ImageComponent("second");

        obj.addComponent(first);
        obj.addComponent(second);

        assertSame(first, obj.getComponent(ImageComponent.class));
    }

    @Test
    void q11_superclassAddedBeforeSubclassResolvesBothCorrectly() {
        GameObject obj = new DummyObject();
        BaseComponent base = new BaseComponent();
        SubComponent sub = new SubComponent();

        obj.addComponent(base);
        obj.addComponent(sub);

        assertSame(base, obj.getComponent(BaseComponent.class));
        assertSame(sub, obj.getComponent(SubComponent.class));
        assertSame(sub, obj.getComponent(ITaggableComponent.class));
    }

    @Test
    void q11_manyComponentsCanBeAdded() {
        GameObject obj = new DummyObject();
        BaseComponent first = new BaseComponent();
        obj.addComponent(first);
        for (int i = 0; i < 50; i++) {
            obj.addComponent(new BaseComponent());
        }
        SubComponent target = new SubComponent();
        obj.addComponent(target);

        assertSame(first, obj.getComponent(BaseComponent.class));
        assertSame(target, obj.getComponent(SubComponent.class));
        assertNull(obj.getComponent(InventoryComponent.class));
    }

    @Test
    void q12_inventoryFieldAndGetterWereRemoved() {
        assertThrows(NoSuchMethodException.class,
                () -> PacmanPlayer.class.getDeclaredMethod("getInventoryComponent"));

        for (Field field : PacmanPlayer.class.getDeclaredFields()) {
            assertFalse(InventoryComponent.class.isAssignableFrom(field.getType()),
                    "PacmanPlayer should not store InventoryComponent in a dedicated field");
        }
    }

    @Test
    void q12_collectsMixedDotsAndCherriesUpToMaxWeight() {
        PacmanPlayer player = new PacmanPlayer(new PacmanGridComponent(1, 1));
        PacmanBonusCherry cherry = new PacmanBonusCherry(new PacmanGridComponent(2, 2));

        // 1 cherry (weight 2.0, score 30) + 8 dots (weight 8.0, score 80) = weight 10.0, score 110
        player.onHit(cherry);
        for (int i = 0; i < 8; i++) {
            player.onHit(new PacmanBonusDot(new PacmanGridComponent(i, 3)));
        }

        // Next dot (weight 1.0) and cherry (weight 2.0) should not fit
        PacmanBonusDot extraDot = new PacmanBonusDot(new PacmanGridComponent(9, 9));
        Vector2 originalDotPos = extraDot.getTransformComponent().position.copy();
        player.onHit(extraDot);

        Inventory inventory = player.getComponent(InventoryComponent.class).getInventory();
        assertEquals(9, inventory.getCurrentCount());
        assertEquals(10.0f, inventory.getTotalWeight());
        assertEquals(110, player.getScore());
        assertEquals(originalDotPos.x, extraDot.getTransformComponent().position.x);
        assertEquals(originalDotPos.y, extraDot.getTransformComponent().position.y);
    }

    @Test
    void q12_onHitUsesComponentLookedUpViaGetComponent() {
        PacmanPlayer player = new PacmanPlayer(new PacmanGridComponent(1, 1));
        InventoryComponent invComp = player.getComponent(InventoryComponent.class);
        invComp.setMaxWeight(1.5f);

        // Cherry weighs 2.0 > 1.5, should not be collected
        player.onHit(new PacmanBonusCherry(new PacmanGridComponent(1, 1)));
        assertEquals(0, invComp.getInventory().getCurrentCount());
        assertEquals(0, player.getScore());

        // Dot weighs 1.0 <= 1.5, should be collected
        player.onHit(new PacmanBonusDot(new PacmanGridComponent(1, 1)));
        assertEquals(1, invComp.getInventory().getCurrentCount());
        assertEquals(10, player.getScore());
    }

    @Test
    void q13_findAllPreservesInterleavedSubtypeOrder() {
        PacmanBonusDot dot1 = new PacmanBonusDot(new PacmanGridComponent(0, 0));
        PacmanObstacle wall = new PacmanObstacle(new PacmanGridComponent(1, 0));
        PacmanBonusCherry cherry = new PacmanBonusCherry(new PacmanGridComponent(2, 0));
        PacmanBonusDot dot2 = new PacmanBonusDot(new PacmanGridComponent(3, 0));

        List<PacmanGameObject> objects = Arrays.asList(dot1, wall, cherry, dot2);
        List<PacmanBonus> bonuses = GameObjects.findAll(objects, PacmanBonus.class);

        assertEquals(3, bonuses.size());
        assertSame(dot1, bonuses.get(0));
        assertSame(cherry, bonuses.get(1));
        assertSame(dot2, bonuses.get(2));
    }

    @Test
    void q13_findAllReturnsIndependentNewList() {
        PacmanBonusDot dot = new PacmanBonusDot(new PacmanGridComponent(0, 0));
        List<GameObject> input = new ArrayList<>();
        input.add(dot);

        List<GameObject> result = GameObjects.findAll(input, GameObject.class);

        assertNotSame(input, result);
        assertEquals(1, result.size());
        assertSame(dot, result.get(0));

        result.clear();
        assertEquals(1, input.size());
        assertTrue(result.isEmpty());
    }
}
