1. **Install dependencies:**
   - Java 11+
   - Maven (build tool; also downloads the JDBC driver and Azure Identity Extensions)
   - An Azure Database for MySQL - Flexible Server instance

2. **Provision Azure Database for MySQL and enable Managed Identity authentication:**

   The application connects to Azure Database for MySQL using **passwordless Managed Identity
   authentication** — no database password is created or stored anywhere. Using the Azure CLI:

   ```bash
   # Sign in and enable Microsoft Entra (Azure AD) authentication on the Flexible Server,
   # then create a database user mapped to your managed identity. No password is set.
   az mysql flexible-server ad-admin create \
     --resource-group <your-resource-group> \
     --server-name <your-azure-mysql-server> \
     --display-name <your-managed-identity-name> \
     --object-id <your-managed-identity-object-id>

   # Connect using a Microsoft Entra access token (no password) to create the database
   # and the managed-identity login, then load the schema.
   #   CREATE DATABASE studentdb;
   #   CREATE AADUSER '<your-managed-identity-name>' IDENTIFIED BY '<managed-identity-client-id>';
   #   GRANT ALL PRIVILEGES ON studentdb.* TO '<your-managed-identity-name>';
   mysql -h <your-azure-mysql-server>.mysql.database.azure.com \
         -u <your-managed-identity-name> \
         --enable-cleartext-plugin \
         --password=$(az account get-access-token \
            --resource-type oss-rdbms \
            --query accessToken -o tsv) \
         studentdb < database/create_table.sql
   ```

3. **Download the JDBC driver and Azure Identity Extensions:**
   ```bash
   mkdir -p mysql-connector
   # Downloads MySQL Connector/J 8.2.0 and com.azure:azure-identity-extensions:1.2.2
   # (plus transitive runtime dependencies) required for passwordless Azure MySQL auth.
   mvn -f deps-pom.xml dependency:copy-dependencies -DoutputDirectory=mysql-connector
   ```

4. **Configure the Azure MySQL connection (passwordless):**
   ```bash
   # Set these environment variables before starting Open Liberty. No password is required —
   # the AzureMysqlAuthenticationPlugin retrieves an Entra access token automatically.
   export MYSQL_SERVER=<your-azure-mysql-server>      # without the .mysql.database.azure.com suffix
   export MYSQL_PORT=3306
   export MYSQL_DATABASE=studentdb
   export MANAGED_IDENTITY_NAME=<your-managed-identity-name>
   export MANAGED_IDENTITY_CLIENT_ID=<your-managed-identity-client-id>
   ```

5. **Build and deploy:**
   ```bash
   mvn clean package
   # Deploy target/OpenLibertyApp.war to your Open Liberty server
   ```