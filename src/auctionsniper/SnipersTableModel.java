package auctionsniper;

import javax.swing.table.AbstractTableModel;

public class SnipersTableModel extends AbstractTableModel implements SniperListener {
    private SniperSnapshot snapshot = SniperSnapshot.joining("");

    @Override
    public void sniperStateChanged(SniperSnapshot newSnapshot) {
        int row = rowMatching(newSnapshot);
        snapshots.set(row, newSnapshot);
        fireTableRowsUpdated(row, row);
    }

    public static String textFor(SniperState state) {
        switch(state) {
            case JOINING: return "Joining";
            case BIDDING: return "Bidding";
            case WINNING: return "Winning";
            case LOSING:  return "Losing";
            case LOST:    return "Lost";
            case WON:     return "Won";
            default: throw new IllegalArgumentException("Unknown state: " + state);
        }
    }


    @Override
    public String getColumnName(int column) {
        return Column.values()[column].name;
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        return Column.values()[columnIndex].valueIn(snapshot);
    }

    private int rowMatching(SniperSnapshot snapshot) {
        for (int i = 0; i < snapshots.size(); i++) {
            if (snapshot.isForSameItemAs(snapshots.get(i))) {
                return i;
            }
        }
        throw new Defect("Cannot find match for " + snapshot);
    }
}

