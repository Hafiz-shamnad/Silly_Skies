# Silly Skies

A desktop app for a small airline: passengers book flights, and staff manage flights and bookings. Built with Java Swing and MySQL.

![Booking a flight](docs/booking.png)

## What it does

| Who | Can do |
| --- | --- |
| Passenger | Create an account, book a flight, cancel a booking, try the demo payment screen |
| Employee | Book for a passenger, look up and edit passengers |
| Admin | Add aircraft and flights, delete flights, look up passengers, manage employee accounts |

![Start screen](docs/home.png)

## Run it

You need JDK 22 or newer, MySQL 8, and the [MySQL Connector/J](https://dev.mysql.com/downloads/connector/j/) JAR saved as `lib/mysql-connector-j.jar`.

1. Get the code: `git clone https://github.com/Hafiz-shamnad/Silly_Skies.git`, then `cd Silly_Skies`
2. Choose a password in `database/schema.sql`, then load the file: `mysql -u root -p < database/schema.sql`
3. Set `DB_PASSWORD` to the same password (`DB_URL` and `DB_USER` can be set too)
4. Compile and start. On Linux or macOS:

```bash
javac -encoding UTF-8 -d out -cp lib/mysql-connector-j.jar $(find src -name "*.java")
java -cp "out:src:lib/mysql-connector-j.jar" EntryUI
```

In Windows PowerShell:

```powershell
javac -encoding UTF-8 -d out -cp lib/mysql-connector-j.jar (Get-ChildItem src -Recurse -Filter *.java).FullName
java -cp "out;src;lib/mysql-connector-j.jar" EntryUI
```

New accounts are passengers. To make the first admin, create an account in the app and run:

```sql
UPDATE silly_skies.users SET user_type = 'admin' WHERE username = 'your-username';
```

## How it works

- Each screen is one class, grouped in `src/Admin`, `src/Employee` and `src/User`
- A booking runs as one transaction: it checks for a free seat, assigns the seat number and saves the ticket, so a flight can't be overbooked
- Cancelling needs the ticket number, name and passport number, and frees the seat

## Security

- Passwords are stored as salted PBKDF2 hashes
- All database queries use parameters, which prevents SQL injection
- The payment screen is a demo. It charges nothing and keeps only the last four digits

## Limits

- The app connects straight to MySQL, so everyone who runs it needs the database password. A public version would need a server in between
- There are no automated tests

## License

[BSD 2-Clause](LICENSE)
