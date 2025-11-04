package auctionsniper;

public class Item {
    public final String identifier;
    public final int stopPrice;

    public Item(String identifier, int stopPrice) {
        this.identifier = identifier;
        this.stopPrice = stopPrice;
    }

    public boolean allowsBid(int bid) {
        return bid <= stopPrice;
    }

    @Override public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Item)) return false;
        Item other = (Item) obj;
        return identifier.equals(other.identifier) && stopPrice == other.stopPrice;
    }

    @Override public int hashCode() {
        return identifier.hashCode() ^ stopPrice;
    }

    @Override public String toString() {
        return String.format("Item: %s (stop price: %d)", identifier, stopPrice);
    }
}
