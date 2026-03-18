erDiagram
    CATEGORY ||--o{ BUDGET : "categorizes"
    CATEGORY ||--o{ EXPENSE : "labels"
    BUDGET ||--o{ EXPENSE : "tracks"
    TAX_LINE ||--o{ EXPENSE : "aggregates"

    CATEGORY {
        string id PK
        string name
        string expenseCategory
        boolean isTaxDeductible
        string taxTip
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
        string taxCategoryId FK
        string budgetCategoryId FK
        string taxLineId FK
        string date
        string merchant
        double amount
        string description
        string receiptImagePath
    }

    TAX_LINE {
        string lineNumber PK
        string title
        double amount
        int receiptCount
    }
