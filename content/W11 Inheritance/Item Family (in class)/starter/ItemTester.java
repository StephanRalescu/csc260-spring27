import java.util.ArrayList;

/** Week 11 In-Class: ItemTester (GIVEN — don't change it). Compare each line with its "Expected". */
public class ItemTester {
    public static void main(String[] args) {
        System.out.println("==== Part 1 ====");
        Item plain = new Item("Silver Ring", 30);
        Weapon axe = new Weapon("Iron Axe", 12, 2);
        Armor mail = new Armor("Chainmail", 35, 3);
        System.out.println(plain.getName() + ", " + plain.getValue() + "   Expected: Silver Ring, 30");
        System.out.println(axe.getName() + ", " + axe.getValue() + ", +" + axe.getAttackBonus() + "   Expected: Iron Axe, 12, +2");
        System.out.println(mail.getName() + ", " + mail.getValue() + ", +" + mail.getDefenseBonus() + "   Expected: Chainmail, 35, +3");

        System.out.println("==== Part 2 ====");
        Potion mead = new Potion("Healing Mead", 5, 10);
        Rune fire = new Rune("Rune of Fire", 20, "8 damage to one enemy");
        Item[] all = {plain, axe, mail, mead, fire};
        String[] expected = {
            "Item: Silver Ring (30 gold)",
            "Weapon: Iron Axe (12 gold), +2 attack",
            "Armor: Chainmail (35 gold), +3 defense",
            "Potion: Healing Mead (5 gold), heals 10 HP",
            "Rune: Rune of Fire (20 gold), 8 damage to one enemy"
        };
        for (int i = 0; i < all.length; i++) {
            System.out.println(all[i].getKind() + ": " + all[i].describe() + "   Expected: " + expected[i]);
        }

        System.out.println("==== Part 3 ====");
        ArrayList<Item> pack = new ArrayList<>();
        pack.add(axe);
        pack.add(mead);
        pack.add(new Potion("Troll Blood", 15, 20));
        pack.add(new Rune("Rune of Warding", 20, "+2 defense for the fight"));
        pack.add(new Weapon("Rune Sword", 40, 4));
        ItemLab.listPack(pack);
        System.out.println("Total value: " + ItemLab.totalValue(pack) + "   Expected: 92");
        Item best = ItemLab.mostValuable(pack);
        System.out.println("Most valuable: " + (best == null ? null : best.getName()) + "   Expected: Rune Sword");
        System.out.println("Potions: " + ItemLab.countKind(pack, "Potion") + ", armor: " + ItemLab.countKind(pack, "Armor")
                + "   Expected: Potions: 2, armor: 0");
        System.out.println("Empty pack: " + ItemLab.totalValue(new ArrayList<>()) + ", " + ItemLab.mostValuable(new ArrayList<>())
                + "   Expected: Empty pack: 0, null");
    }
}
