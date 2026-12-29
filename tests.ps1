# Tests fonctionnels du TP JMS : ActiveMQ et l'application doivent tourner.
$ErrorActionPreference = "Stop"
$api = "http://localhost:8081/api"

function Envoyer-Commande($id, $client, $montant) {
    $json = @{ id = $id; client = $client; montant = $montant } | ConvertTo-Json -Compress
    Invoke-RestMethod -Method Post -Uri "$api/commandes" -ContentType "application/json" -Body $json
}

function Pause-Capture($texte) {
    Write-Host "CAPTURE : $texte" -ForegroundColor Yellow
    Read-Host "Appuie sur Entree pour continuer" | Out-Null
}

Write-Host "`n1. Queue : une commande valide" -ForegroundColor Cyan
Envoyer-Commande "CMD-001" "Alice" 99.90
Pause-Capture "logs IntelliJ -> screens\01-queue.png"

Write-Host "`n2. Competing consumers : 6 commandes" -ForegroundColor Cyan
1..6 | ForEach-Object { Envoyer-Commande "CMD-10$_" "Client$_" (10 * $_) }
Pause-Capture "logs IntelliJ -> screens\02-competing-consumers.png"

Write-Host "`n3. Relivraison : montant negatif (attends 10 secondes)" -ForegroundColor Cyan
Envoyer-Commande "CMD-ERR" "Bob" -5
Start-Sleep -Seconds 10
Pause-Capture "logs IntelliJ (tentatives 1 a 7) -> screens\03-redelivery.png"

Write-Host "`n4. Dead Letter Queue" -ForegroundColor Cyan
Write-Host "Ouvre http://localhost:8161/admin/queues.jsp : ActiveMQ.DLQ contient le message"
Pause-Capture "console ActiveMQ -> screens\04-dlq.png"

Write-Host "`n5. Topic : une notification pour deux abonnes" -ForegroundColor Cyan
Invoke-RestMethod -Method Post -Uri "$api/notifications?message=Promo%20du%20jour"
Pause-Capture "logs IntelliJ (Email et SMS) -> screens\05-topic.png"

Write-Host "`nTests termines." -ForegroundColor Green
