პროექტის დასასტარტად, გამოიძახეთ:

```bash
git clone https://github.com/lukadavla/WidgeraApp.git
```

პროექტში არის frontend (ReactJS) და backend (Java-Spring Boot) პროექტები.

იმისთვის, რომ LLM-ით ისარგებლოთ, გახსენით docker-compose.yml იგივე დირექტორიაში და შეცვალეთ LLM_API_KEY. (LLM_API_KEY:-{აქ თქვენი API KEY})

შედით პროექტში:

```bash
cd WidgeraApp
```

გამოიძახეთ docker:

```bash
docker compose up --build
```

