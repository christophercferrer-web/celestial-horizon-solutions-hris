cd "d:\Programs\projects\chs\celestial-horizon-solutions-hris"

# Get list of retained HTML pages (without .html extension)
$retainedHtml = @(
    "about-me","add-user","alphalist","credit-debit-reference",
    "departments","disciplinary-actions","employee-attendance-list",
    "employee-attendance","employee-separation","employees-list",
    "hr-dashboard","job-positions","late","late-substitution-summary",
    "leave-management","leave-types","my-leave-requests","navigation",
    "payroll","payroll-credit-debit","payroll-dashboard","payroll-employees",
    "payroll-register-report","payroll-summary-report","payroll-transaction-prooflist",
    "payslip","performance-evaluations","sidebar","sign-in","system-configuration","user-list"
) | ForEach-Object { "$_.html" }

# Get all Java controller files
$javaControllers = Get-ChildItem -File -Recurse -Path "src/main/java" -Filter *Controller.java

Write-Host "=== Java Controllers Found ==="
$javaControllers | ForEach-Object { Write-Host $_.Name }

Write-Host ""
Write-Host "=== Mapping Controllers to HTML Pages ==="

foreach ($controller in $javaControllers) {
    $controllerName = $controller.BaseName
    # Extract the short name (e.g., "employee-controller" from "com\hris\people\controller\employee-controller.java")
    $shortName = $controllerName -replace ".*\\", ""
    
    $foundMatch = $false
    foreach ($html in $retainedHtml) {
        if ($shortName -match [regex]::escape($html.Replace(".html", "").Replace("-", "")) -or
            $shortName -match [regex]::escape($html) -or
            $html -match [regex]::escape($shortName)) {
            $foundMatch = $true
            break
        }
    }
    
    if (-not $foundMatch) {
        Write-Host "UNUSED: $($controller.Name)" -ForegroundColor Red
    } else {
        Write-Host "USED:   $($controller.Name)" -ForegroundColor Green
    }
}
