# Active Directory verification

On December 10, 2026, all four team accounts successfully signed in to WS01. The application account `adlyzis-ro` read the `lab.local` directory over LDAPS with certificate and hostname validation. The audit policy applied to DC01 and WS01. The team verified a controlled failed sign-in (event 4625) and a benign directory edit (event 5136). [Issue #1 verification record](https://github.com/creepout777/ADlyzis/issues/1#issuecomment-7591638703)

To check the current baseline, run the following from the repository root in an elevated Windows PowerShell session on DC01 or WS01.

```powershell
.\scripts\Check-ADlyzisLab.ps1
```

The checker reports domain membership, the effective sign-in audit policy, and recent 4624 and 4625 event timestamps. On a domain-joined WS01 it also checks the secure channel. The team sign-ins, LDAPS read, and directory edit above were verified separately.
