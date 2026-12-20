# TP 27 : Test de charge & Observabilité : Concurrence + Verrou DB + Resilience4j + Actuator Metrics

Ouvrez les labs 270 et 271. Lancez `mvn verify`, puis renseignez `BOOK_DB_PASSWORD` et `BOOK_ROOT_PASSWORD` dans l’environnement ou un fichier `.env` local. Démarrez trois instances et la base avec `docker compose up -d --build --wait`.

1. Vérifiez `/api/debug/instance` sur les ports 18070, 18071 et 18072.
2. Lancez `python3 exercise.py`. Le script crée un livre avec cinq exemplaires, puis attend cinq emprunts validés, 45 refus et un stock de 0 sur les trois instances.
3. Consultez `/api/books/ID` avec le numéro affiché par le script. Le service pricing répond depuis le port 18073.
4. Exécutez `docker compose stop pricing` et répétez la lecture. Le service livre répond encore avec `pricing.source=unavailable`. Comparez `/actuator/metrics/resilience4j.retry.calls` et `/actuator/metrics/resilience4j.circuitbreaker.calls`.

Le profil de développement utilise H2. Pour tester hors conteneur, lancez une instance Spring en profil `pricing` et une autre sans profil explicite.
