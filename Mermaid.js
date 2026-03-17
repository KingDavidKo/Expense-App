erDiagram
    CATEGORY ||--o{ BUDGET : "contains"
    CATEGORY ||--o{ EXPENSE : "labels"
    BUDGET ||--o{ EXPENSE : "tracks"
    TAX_LINE ||--o{ EXPENSE : "aggregates"

    CATEGORY {
        string id PK
        string name
        boolean isTaxDeductible
    }

    BUDGET {
        string id PK
        string name
        double limit
        double spent
        string period
        string categoryId FK
    }

    EXPENSE {
        string id PK
        string taxCategory FK
        string budgetCategory FK
        string taxLineId FK
        string date
        string merchant
        double amount
    }

    TAX_LINE {
        string lineNumber PK
        string title
        double amount
        int receiptCount
    }