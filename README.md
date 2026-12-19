# Energy Project Management System (EPMS)

EPMS is a desktop database application developed as an academic project to support the management and monitoring of energy projects. It brings project records, funding, procurement, activities, and reporting into one integrated system.

## Features

- **Dashboard:** Overview of projects, funding, project statuses, and key performance indicators.
- **Project management:** Register projects, manage their budgets and timelines, update lifecycle statuses, and close completed projects.
- **Project workspace:** Manage concept notes, beneficiaries, funding, tenders, activities, and supporting documents.
- **Organizations:** Manage donors, contractors, and beneficiary organizations.
- **Funding management:** Track approved funding, commitments, disbursements, and funding gaps.
- **Tender management:** Register tenders, compare contractor offers, record evaluations, award contracts, and manage contract dates.
- **Activities:** Record site visits, assessments, implementation progress, and handover activities.
- **Reports and analytics:** Filter project records and generate PDF reports using JasperReports.
- **User management:** Manage user accounts, roles, profiles, and notifications.
- **User interface:** JavaFX screens with light and dark themes.

## Technologies

| Technology | Purpose |
|---|---|
| Java | Application and business logic |
| JavaFX and FXML | Desktop user interface |
| JavaFX CSS | Interface styling and themes |
| PostgreSQL | Relational database |
| JDBC | Database connectivity |
| Maven | Dependency management and build |
| JasperReports | PDF reporting |

## Project Structure

```text
Energy-Project-Management-System/
├── database/          # Database SQL scripts
├── src/main/
│   ├── java/          # Java application code
│   └── resources/     # FXML, CSS, images, and report templates
├── pom.xml            # Maven configuration
└── README.md
```

## Installation and Running

### Prerequisites

- JDK compatible with the version configured in `pom.xml`
- Apache Maven
- PostgreSQL
- pgAdmin (optional)
- A Java IDE such as NetBeans (optional)

### Setup

1. Clone the repository:

   ```bash
   git clone https://github.com/noory7167/Energy-Project-Management-System.git
   cd Energy-Project-Management-System
   ```

2. Create a local PostgreSQL database.
3. Execute the schema script from the `database/` directory, followed by the sample data script if included.
4. Configure the application's database connection to match your local PostgreSQL database name, port, username, and password. Use local credentials and do not publish real passwords.
5. From the project directory, build and run the application:

   ```bash
   mvn clean javafx:run
   ```

   Alternatively, open the Maven project in NetBeans and run it.

## Project Lifecycle

Registration → Concept Note → Technical Screening → Funding → Tendering → Contractor Selection → Implementation → Handover → Project Closure

## Testing

An end-to-end demonstration scenario was tested using a sample solar energy project. The scenario covered project registration, funding and disbursement calculations, contractor offers, tender date validation, contract award, project closure, and financial PDF report generation.

## Academic Use

This application was developed for an academic database project. It is a demonstration system and is not an official production deployment of the Palestinian Energy and Natural Resources Authority.
