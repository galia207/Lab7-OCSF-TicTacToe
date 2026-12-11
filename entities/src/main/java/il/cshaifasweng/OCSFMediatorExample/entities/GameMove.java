
package il.cshaifasweng.OCSFMediatorExample.entities;

import java.io.Serializable;

public class GameMove implements Serializable {

    private static final long serialVersionUID = 1L;

    private final int row;
    private final int column;

    public GameMove(int row, int column) {
        this.row = row;
        this.column = column;
    }

    public int getRow() {
        return row;
    }

    public int getColumn() {
        return column;
    }
}
