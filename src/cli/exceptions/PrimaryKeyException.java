package cli.exceptions;

/**
 * Exception thrown when the user attempts to add a row in a table that
 * violates uniqueness constraints.
 */
public class PrimaryKeyException extends Exception {
    private final String tableName;
    private final String[] primaryKeyAttributes;

    public PrimaryKeyException(String tableName, String[] primaryKeyAttributes) {
        super();

        this.tableName = tableName;
        this.primaryKeyAttributes = primaryKeyAttributes.clone();
    }

    public String getTableName() { return tableName; }

    public String[] getPrimaryKeyAttributes() { return primaryKeyAttributes.clone(); }
}
