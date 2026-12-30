# Access

Who can see what, how to change it, and where the secrets are.

## Today: personal tokens

- The app's sign-in page checks nothing. The personal **feed token** gives access.
- The feed server looks the token up in its **access file** and returns only the
  machines in that person's Wazuh groups. The app cannot widen this.
- Only the live feed is restricted. The other screens show the same demo data to
  everyone.

The access file is a JSON file on the server. It holds the SHA-256 digest of each
token, never the token itself:

```json
{
  "operator-name": {
    "token_sha256": "<64 lowercase hex characters>",
    "groups": ["view-ws01"]
  }
}
```

### Choose which machines a person sees

Example: only WS01.

1. On the Wazuh server, create a group and add the agent. The agent stays in
   `default` and keeps its settings. Do not use `-f`, it removes the other groups.
   ```bash
   sudo /var/ossec/bin/agent_groups -a -g view-ws01 -q
   sudo /var/ossec/bin/agent_groups -a -i <WS01_AGENT_ID> -g view-ws01 -q
   ```
2. In the access file, set the person's `groups` to `["view-ws01"]`.
3. Restart the feed service. It reads the file only at startup.

Do not give a restricted person `default`. It contains DC01 and WS01, and
[new agents join it](https://documentation.wazuh.com/current/user-manual/agent/agent-management/grouping-agents.html)
unless another group is set.

### Add a person

1. Generate a random token and store it in an Infisical share restricted to that
   person. Add the share link to `/desktop-tokens`.
2. Add its SHA-256 digest and their groups to the access file, then restart the
   feed service.
3. Allow their public IP address on TCP 8443 in the AWS security group.
4. They start the app as described in [wazuh-feed.md](wazuh-feed.md#start-the-app-with-the-live-feed).

### Remove a person

Delete their entry from the access file and restart the feed service. Then remove
their AWS rule, their Infisical share and its link in `/desktop-tokens`.

## AD accounts (rollout pending)

Tracked in [issue #7](https://github.com/creepout777/ADlyzis/issues/7).

- People will sign in with their `lab.local` account. The feed server, not the app,
  will check the password with DC01 over LDAPS.
- AD groups such as `ADlyzis-View-WS01` will replace the access file. Changing what a
  person sees will mean changing their AD group, with no restart.
- The server must refuse empty passwords, because AD can
  [accept them by default](https://devolutions.net/blog/why-active-directory-ldap-unauthenticated-binds-should-be-disabled-and-how-to-do-it/).
- `ADlyzis-Admins`, `ADlyzis-Analysts-T2`, `ADlyzis-Analysts-T1` and
  `ADlyzis-Auditors` already exist in AD. They will decide what a person may do.
  The app does not use them yet.

### Feed-server pilot

The feed server can run in AD mode with `--ad-auth` after installing
`scripts/requirements-ad-auth.txt` in its Python environment. Test in a separate
instance until the desktop sign-in has been verified with issue #9's
infrastructure. The deployed feed still uses the access-file mode above.

The Wazuh viewer groups are ready. The existing Indexer reader is scoped to
WS01 and can retrieve its alerts by agent ID. Use it to verify the WS01-only
pilot. A pilot that serves DC01 events will need an Indexer policy with an
explicit DC01 scope. Trusted LDAPS, the mapped groups, and an isolated live
WS01 sign-in have been verified with temporary lab accounts. Configure the
permanent `adlyzis-ro` credential in the service's private environment for
rollout. See the [lab checks](lab.md#infrastructure-checks-for-the-ad-pilot).

Set these variables in the feed service environment. Keep values in the team's
private configuration.

| Variable | Purpose |
| --- | --- |
| `ADLYZIS_AD_HOST` | DC01 DNS hostname from its LDAPS certificate |
| `ADLYZIS_AD_CA` | Path to the trusted CA certificate for DC01 |
| `ADLYZIS_AD_READER`, `ADLYZIS_AD_READER_PASSWORD` | Read-only directory account and password |
| `ADLYZIS_AD_BASE_DN` | Directory search base, defaults to `DC=lab,DC=local` |
| `ADLYZIS_AD_WS01_GROUP_DN`, `ADLYZIS_AD_DC01_GROUP_DN` | Full AD group DNs mapped to `view-ws01` and `view-dc01` |

`POST /api/auth/sign-in` accepts a JSON object with `username` and `password`.
It returns the canonical lab username, a bearer session token, and `expires_in`
in seconds. The desktop sends the same fields as an encoded form and requests
the three response fields as a single tab-separated row. Use the token for the
alert feed and for `POST /api/auth/sign-out`.
Sessions expire after eight hours or after the service restarts. The service
rechecks direct AD membership every five minutes on the next feed request and
refuses access when refresh fails. `--ad-auth` and `--access-file` are mutually
exclusive. Keep the old access file and tokens until the desktop cutover is verified.

For the desktop pilot, set `adlyzis.auth.ad` to `true` and set
`adlyzis.wazuh.url` to the pilot's HTTPS alert endpoint. For example, from PowerShell:

```powershell
$env:JDK_JAVA_OPTIONS = '-Dadlyzis.auth.ad=true -Dadlyzis.wazuh.url=https://HOSTNAME:8443/api/wazuh/alerts'
.\mvnw.cmd javafx:run
```

Enter your own `LAB\username` or `username@lab.local` and AD password on the
sign-in screen. The app uses the session from the server and shows the account
in the sidebar. Use the sidebar account menu to sign out.

### Parallel rollout

Run the AD backend on loopback port `8767` with the
[systemd unit](deployment/adlyzis-ad-feed.service). Provide the read-only AD
password from Infisical as the unit's `ad-reader.password` credential. After
verifying the backend, include the [AD routes](deployment/adlyzis-ad-routes.nginx.inc)
in the existing HTTPS server and set `adlyzis.wazuh.url` to its
`/ad/api/wazuh/alerts` endpoint. The legacy `/api/wazuh/alerts` endpoint keeps
accepting existing desktop tokens during the migration.

Test the new endpoint with a WS01 viewer and check that a direct request for
DC01 is refused. Wait for each teammate to verify their AD sign-in before
retiring their individual token.

## Secrets

Everything is in the team's [Infisical](https://infisical.com) project `ADlyzis`,
environment **Development**. This repository is public: write folder names here,
never values.

| Folder | Contains |
| --- | --- |
| `/aapanel` | aaPanel URL and login |
| `/ad` | Domain accounts, including the read-only `adlyzis-ro` |
| `/db` | PostgreSQL connection and password |
| `/desktop-tokens` | One link per person to their feed token. Each link opens only for that person's Infisical account. |
| `/machines` | Machine access: SSH key, Windows accounts (to be confirmed) |
| `/wazuh` | Wazuh dashboard, API and indexer accounts |

**To be confirmed:** the folder and secret name that hold the access file's path.

The lab SSH key and the shared Wazuh accounts bypass the machine limits, so give
them to admins only. Never share a token link without restricting it to one person.
