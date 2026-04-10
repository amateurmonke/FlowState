# FlowState: ETL Workflow Orchestrator

A lightweight, MVC-based ETL pipeline orchestration system built with Spring Boot 3.2, Java 17, and Thymeleaf. Define data transformation workflows as JSON, execute them via a DAG, and track results in real-time.

---

## Features

- **DAG-based Orchestration**: Workflows execute as directed acyclic graphs with automatic topological sorting
- **5 ETL Step Types**: CSV reading, null removal, filtering, aggregation, and dual-output (MySQL + CSV)
- **Intuitive Web UI**: Step builder with dropdowns, live JSON preview, and bidirectional sync
- **Audit Logging**: Observer pattern tracks every step execution for transparency
- **Zero Heavy Dependencies**: Built on Spring Boot, standard Java I/O, and JDBC

---

## Tech Stack

- **Framework:** Spring Boot 3.2
- **Language:** Java 17
- **Database:** MySQL 8.0+
- **Frontend:** Thymeleaf (server-side rendering)
- **Build:** Maven 3.8+

---


## Architecture

### MVC Structure
- **Model:** `Workflow`, `StepDefinition`, `WorkflowContext`, `StepResult`, `ExecutionResult`
- **View:** Thymeleaf templates (`index.html`, `workflow.html`, `login.html`)
- **Controller:** `ViewController` (UI), `WorkflowController` (REST API)

### Key Components
- **ExecutionEngine:** Topological sort (Kahn's algorithm) + sequential step execution
- **StepFactory:** Creates step instances from action names
- **Step interface:** Strategy pattern. Each step type implements independently
- **ExecutionListener:** Observer pattern. Audit logging and event tracking
- **ExecutionResult.Builder:** Builder pattern. Immutable result accumulation

---

## Setup & Running

### 1. Prerequisites
- Java 17+
- MySQL 8.0+ running on `localhost:3306`
- Maven 3.8+

### 2. Database
```bash
mysql -u root -p
CREATE DATABASE flowstate;
```

### 3. Update Credentials
Edit `src/main/resources/application.properties`:
```properties
spring.datasource.username=root
spring.datasource.password=<your-mysql-password>
app.admin.password=admin123  # Change this to a secure password
```

### 4. Build & Run
```bash
mvn clean install
mvn spring-boot:run
```

Open http://localhost:8080 in your browser.

---

## Usage

### As an Analyst
1. Navigate to home page to see all workflows
2. Click a workflow name to view it
3. Click **Run Pipeline** to execute
4. View step-by-step results in the results table

### As an Admin
1. Click **Admin Login** (top right)
2. Enter password: `admin123`
3. Create new workflow:
   - Name it (e.g. "Sales ETL Pipeline")
   - Add steps using the dropdown builder
   - Configure each step (file path, filter rules, aggregation, output table)
   - Live JSON preview on the right
   - Click **Create Workflow**
4. Edit or delete workflows later (View → Edit button)

---

## Example Workflow

Create a workflow to process `testing/sales.csv`:

```json
{
  "input": {},
  "steps": [
    {
      "name": "extract",
      "action": "read_csv",
      "file": "testing/sales.csv"
    },
    {
      "name": "remove_blanks",
      "action": "remove_nulls"
    },
    {
      "name": "filter_high_value",
      "action": "filter",
      "field": "amount",
      "operator": ">",
      "value": "5000",
      "depends_on": ["extract"]
    },
    {
      "name": "aggregate_by_region",
      "action": "aggregate",
      "groupBy": "region",
      "operation": "SUM",
      "field": "amount",
      "depends_on": ["filter_high_value"]
    },
    {
      "name": "save_results",
      "action": "save_output",
      "table": "sales_summary",
      "csvFile": "/tmp/sales_summary.csv",
      "depends_on": ["aggregate_by_region"]
    }
  ]
}
```

1. Click **Admin Login**, enter `admin123`
2. Copy the above JSON into the JSON editor
3. Click **Create Workflow**
4. Run it and see results

---

## Execution Flow

1. **User creates workflow** via web form or API → JSON stored in MySQL
2. **User runs workflow** → `WorkflowService.execute(id)` called
3. **Parse workflow JSON** → `StepDefinition` list extracted
4. **Topological sort** → `ExecutionEngine.topologicalSort()` orders steps by dependencies
5. **Execute steps sequentially**:
   - For each step, `factory.create(action)` retrieves the strategy
   - Call `step.execute(context, config)`. Step reads context, computes, updates context
   - `ExecutionListener` observers notified of each event
   - `AuditLogger` logs to SLF4J
6. **If any step fails**, pipeline halts; `ExecutionResult` marks `success=false`
7. **Results table rendered** with step name, message, success status

---

## Testing Sample Data

A sample CSV is included at `testing/sales.csv`. 
Use this to test workflows without setting up external data.