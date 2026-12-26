# ADlyzis PostgreSQL access

This is the access-guide addition for [issue #3](https://github.com/creepout777/ADlyzis/issues/3).

PostgreSQL 16.16 was installed through aaPanel's PostgreSQL Manager. The `adlyzis` database appears in aaPanel's inventory. A real SSH tunnel from the Windows PC connected successfully as `adlyzis_app`. The application role has no superuser, role-creation, or database-creation privileges. The five reserved Wazuh ports remained free after setup.

## MobaXterm tunnel

Create a **Local port forwarding** tunnel in the MobaXterm **Tunneling** menu. Use the current Ubuntu gateway and SSH credentials from the team's private guide.

| Setting | Value |
| --- | --- |
| SSH server | Existing Ubuntu lab gateway |
| SSH login | Existing lab SSH account |
| Forwarded local port | `5432` |
| Remote server | `127.0.0.1` on the SSH server |
| Remote port | `5432` |

If your computer already uses local port `5432`, choose `15432` as the forwarded local port and use it in the client command. Keep the remote port at `5432`.

For aaPanel, create a second local forward to `127.0.0.1:17800` on the same SSH server. Use `17800` as the local port and the HTTPS entrance URL from `/aapanel` in Infisical Development.

## Verify the setup

1. Before installation, record the Ubuntu host's listeners with `sudo ss -lntup`. After setup, compare against the baseline. Keep ports `443`, `1514`, `1515`, `9200`, and `55000` available to Wazuh, including any Wazuh listeners already in place.
2. In aaPanel, verify that the `adlyzis` database is visible. Confirm PostgreSQL listens only on loopback and that `adlyzis_app` can log in without superuser privileges.
3. Store database credentials under `/db` and panel credentials under `/aapanel` in the team's Infisical vault. Keep panel access private.
4. Have a teammate start the tunnel from their own computer and run this check using the database password from Infisical.

```powershell
psql -h 127.0.0.1 -p 5432 -U adlyzis_app -d adlyzis -W -c "SELECT current_database(), current_user;"
```

Expect database `adlyzis` and user `adlyzis_app`.

The database and panel credentials were imported into the team's `/db` and `/aapanel` vault folders in Infisical Development. Both folders were verified after import.

[aaPanel setup](https://www.aapanel.com/docs/guide/quickstart.html) · [PostgreSQL listener settings](https://www.postgresql.org/docs/16/runtime-config-connection.html) · [Wazuh architecture and ports](https://documentation.wazuh.com/current/getting-started/architecture.html)
