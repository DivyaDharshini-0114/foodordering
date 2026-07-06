# Script to set up Windows Scheduled Task for auto-commits
# Run this once to set up the scheduled task

$taskName = "FoodDelivery-AutoCommit"
$scriptPath = "C:\Users\admin\food-delivery-system\backend\auto-commit.ps1"
$workingDirectory = "C:\Users\admin\food-delivery-system\backend"

# Create the scheduled task action
$action = New-ScheduledTaskAction -Execute "PowerShell.exe" -Argument "-ExecutionPolicy Bypass -File `"$scriptPath`"" -WorkingDirectory $workingDirectory

# Create the scheduled task trigger (every 5 minutes)
$trigger = New-ScheduledTaskTrigger -Once -At (Get-Date) -RepetitionInterval (New-TimeSpan -Minutes 5) -RepetitionDuration (New-TimeSpan -Days 365)

# Create the scheduled task settings
$settings = New-ScheduledTaskSettingsSet -AllowStartIfOnBatteries -DontStopIfGoingOnBatteries -StartWhenAvailable

# Register the scheduled task
try {
    Register-ScheduledTask -TaskName $taskName -Action $action -Trigger $trigger -Settings $settings -Description "Automatically commits changes to food delivery system every 5 minutes"
    Write-Host "Scheduled task '$taskName' created successfully!"
    Write-Host "The task will run every 5 minutes and automatically commit any changes."
} catch {
    Write-Host "Error creating scheduled task: $($_.Exception.Message)"
    Write-Host "You may need to run this script as Administrator."
}

Write-Host "`nTo manage the task:"
Write-Host "- View: Get-ScheduledTask -TaskName '$taskName'"
Write-Host "- Start: Start-ScheduledTask -TaskName '$taskName'"
Write-Host "- Stop: Stop-ScheduledTask -TaskName '$taskName'"
Write-Host "- Remove: Unregister-ScheduledTask -TaskName '$taskName' -Confirm:`$false"