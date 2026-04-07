package de.dami22.dShop;

import java.util.HashMap;
import org.bukkit.entity.Player;
import java.util.UUID;
import java.util.Map;

class Session
{
    Type type;
    String catId;
    String itemId;
    int page;
    int buyAmount;
    private static final Map<UUID, Session> MAP;
    
    Session(final Type t) {
        this.page = 0;
        this.buyAmount = 1;
        this.type = t;
    }
    
    static void setMain(final Player p) {
        Session.MAP.put(p.getUniqueId(), new Session(Type.MAIN));
    }
    
    static void setCat(final Player p, final String catId, final int page) {
        final Session s = new Session(Type.CATEGORY);
        s.catId = catId;
        s.page = page;
        Session.MAP.put(p.getUniqueId(), s);
    }
    
    static void setBuy(final Player p, final String catId, final String iId, final int amt) {
        final Session s = new Session(Type.BUY);
        s.catId = catId;
        s.itemId = iId;
        s.buyAmount = amt;
        Session.MAP.put(p.getUniqueId(), s);
    }
    
    static Session get(final Player p) {
        return Session.MAP.get(p.getUniqueId());
    }
    
    static void remove(final Player p) {
        Session.MAP.remove(p.getUniqueId());
    }
    
    static boolean has(final Player p) {
        return Session.MAP.containsKey(p.getUniqueId());
    }
    
    static {
        Session.MAP = new HashMap();
    }
    
    enum Type
    {
        public static final enum Type MAIN;
        public static final enum Type CATEGORY;
        public static final enum Type BUY;
        
        public static Type valueOf(final String name) {
            return Enum.valueOf(Type.class, name);
        }
        
        static {
            Type.MAIN = new Type("MAIN", 0);
            Type.CATEGORY = new Type("CATEGORY", 1);
            Type.BUY = new Type("BUY", 2);
            Type.$VALUES = $values();
        }
    }
}
