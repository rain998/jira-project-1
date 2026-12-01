Set-Location -LiteralPath $PSScriptRoot

if (Get-NetTCPConnection -LocalPort 8080 -State Listen -ErrorAction SilentlyContinue) {
    throw 'Stop Planetarium before resetting the test database.'
}
if (-not (Get-Command python -ErrorAction SilentlyContinue)) {
    throw 'Python is required to reset the SQLite database.'
}

# setup-reset.sql drops and recreates the sample tables and users.
python -c "import sqlite3,pathlib; db=pathlib.Path('application/planetarium.db'); sql=pathlib.Path('application/setup-reset.sql').read_text(); con=sqlite3.connect(db); con.executescript(sql); con.close()"
if ($LASTEXITCODE -ne 0) { throw 'Database reset failed.' }
Write-Host 'Reset application/planetarium.db from application/setup-reset.sql'
