erDiagram
    CATEGORIES --o{ BUDGETS : "limits by"
    CATEGORIES --o{ EXPENSES : "categorizes"
    TAX_LINES ||--o{ EXPENSES : "associated with"

    CATEGORIES {
        string id PK
        string name
        string expense_category
        boolean is_tax_deductible
        string tax_tip
        string user_id
    }

    BUDGETS {
        string id PK
        string name
        double limit_amount
        double spent
        string period
        string category_id FK
    }

    EXPENSES {
        string id PK
        string date
        string merchant
        double amount
        string tax_category
        string cra_tax_line_number
        string budget_category
        string description
        string receipt_image_path
    }

    TAX_LINES {
        string line_number PK
        string title
        double amount
        int receipt_count
        string user_id
    }
