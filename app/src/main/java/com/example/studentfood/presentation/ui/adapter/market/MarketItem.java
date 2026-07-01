package com.example.studentfood.presentation.ui.adapter.market;

public class MarketItem {
    public enum Type {
        STATS,
        TITLE,
        SHIMMER,
        ITEM,
        EMPTY
    }

    public final Type type;
    public final Object data;

    public MarketItem(Type type, Object data) {
        this.type = type;
        this.data = data;
    }

    public static class MarketStats {
        public final int marketCount;
        public final int convenienceCount;
        public final int supermarketCount;

        public MarketStats(int marketCount, int convenienceCount, int supermarketCount) {
            this.marketCount = marketCount;
            this.convenienceCount = convenienceCount;
            this.supermarketCount = supermarketCount;
        }
    }
}
