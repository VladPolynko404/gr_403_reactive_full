<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Кава-машина — Demo</title>
</head>
<body>
<h1>Система: Кава-машина (Demo)</h1>

<h2>Доступні напої</h2>
<ul>
    <#list drinks as d>
        <li>${d.name} (id=${d.id}) — price: ${d.price} — portions: ${d.portions}</li>
    </#list>
</ul>

<h2>Користувачі</h2>
<ul>
    <#list users as u>
        <li>${u.name} (id=${u.id}) — balance: ${u.balance}</li>
    </#list>
</ul>

<p>API endpoints:</p>
<ul>
    <li>GET /drinks — list drinks (JSON)</li>
    <li>GET /users — list users (JSON)</li>
    <li>GET /ingredients — ingredient stock (JSON)</li>
    <li>POST /purchase — purchase request JSON</li>
    <li>POST /admin/refill — admin refill request JSON</li>
</ul>

</body>
</html>
