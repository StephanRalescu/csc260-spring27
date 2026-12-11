// ============================================================
// Week 6 In-Class Assignment: The Armory (Niflheim)
// Topic: Object Identity, Reuse, and Shared Behavior in Java
// File: Weapon.java
//
// Instructions:
//   Complete each part AFTER the matching lecture section of
//   "Objects Continued (Hero)". Then build WeaponTester (Part 4)
//   to check your work.
// ============================================================

public class Weapon {

    // ============================================================
    // PART 1: Object Identity and Reference Semantics
    // >> Begin after the lecture section on reference variables,
    //    aliasing, object independence, and null <<
    //
    // Instance variables (all private):
    //   - name      (String)   e.g. "Iron Axe"
    //   - forgedBy  (String)   the smith, e.g. "Brokk"
    //   - wear      (int)      0 = brand new
    //
    // Constructor:
    //   Weapon(String name, String forgedBy)
    //     Sets name and forgedBy. Sets wear to 0.
    //
    // Methods:
    //   String getName()      - returns the name
    //   String getForgedBy()  - returns the smith's name
    //   int    getWear()      - returns the wear
    //   void   fight()        - a full fight: adds 10 wear
    //   void   repair()       - the blacksmith restores it: wear back to 0
    //   void   strike()       - a single strike: adds 1 wear
    // ============================================================

    // TODO: private instance variables


    // TODO: constructor Weapon(String name, String forgedBy)


    // TODO: getName(), getForgedBy(), getWear()


    // TODO: fight(), repair(), strike()


    // ============================================================
    // PART 2: Constructor Refinement and Class-Wide State
    // >> Begin after the lecture section on this, constructor
    //    chaining, and static fields <<
    //
    // Task A: a static counter and an id.
    //   - Add a private static int forgedCount (starts at 0)
    //   - Add a private int id
    //   - In the TWO-argument constructor, increment forgedCount
    //     and set this.id = forgedCount
    //     (Task B's constructors chain to it, so the counting
    //      only needs to happen in this one place.)
    //   - Add a static method:    int getForgedCount()
    //   - Add an instance method: int getId()
    //
    // Task B: constructor chaining.
    //   - Weapon(String name): forgedBy is "Unknown smith".
    //     Chain to the two-argument constructor with this(...).
    //   - Weapon(): name is "Rusty Blade".
    //     Chain to the one-argument constructor with this(...).
    // ============================================================

    // TODO: static forgedCount and id fields


    // TODO: update your Part 1 constructor to count and number each weapon


    // TODO: Weapon(String name) using this(...)


    // TODO: Weapon() using this(...)


    // TODO: static getForgedCount() and getId()


    // ============================================================
    // PART 3: Static Constants, Utility Methods, and Overloading
    // >> Begin after the lecture section on static constants,
    //    utility methods, and method overloading <<
    //
    // Task A: overloading.
    //   Your fight() adds 10 wear. Add an overloaded version
    //     void fight(int strikes)
    //   that adds exactly that many wear points.
    //
    // Task B: see ArmoryUtils.java.
    //
    // Task C: add to Weapon:
    //     boolean isBroken()
    //   Returns true if wear is MORE than ArmoryUtils.BREAK_POINT.
    //
    // Task D: see ArmoryUtils.java.
    // ============================================================

    // TODO: overloaded fight(int strikes)


    // TODO: isBroken()

}
