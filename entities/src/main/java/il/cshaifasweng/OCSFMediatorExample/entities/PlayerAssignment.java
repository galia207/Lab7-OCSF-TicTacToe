
package il.cshaifasweng.OCSFMediatorExample.entities;

import java.io.Serializable;

public class PlayerAssignment implements Serializable {

    private static final long serialVersionUID = 1L;

    private final char symbol;

    public PlayerAssignment(char symbol) {
        this.symbol = symbol;
    }

    public char getSymbol() {
        return symbol;
    }
}
