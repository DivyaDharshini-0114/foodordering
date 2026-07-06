# Auto-commit script for food delivery system
# Run this script every 5 minutes to automatically commit changes

$timestamp = Get-Date -Format "yyyy-MM-dd HH:mm:ss"
$commitMessage = "Auto-commit: $timestamp"

# Check if there are any changes
$status = git status --porcelain
if ($status) {
    Write-Host "Changes detected, committing..."
    git add .
    git commit -m $commitMessage
    Write-Host "Committed changes at $timestamp"
    
    # Try to push if remote is configured
    $remotes = git remote
    if ($remotes) {
        Write-Host "Attempting to push changes..."
        git push
    } else {
        Write-Host "No remote repository configured. Commit saved locally."
    }
} else {
    Write-Host "No changes detected at $timestamp"
}