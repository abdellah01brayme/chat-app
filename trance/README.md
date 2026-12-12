docker run --name User-postgres -e POSTGRES_DB=ft_transcendence -e POSTGRES_USER=ft_user -e POSTGRES_PASSWORD=1234 -p 5432:5432 -d postgres

docker exec -it container_name psql -U ft_user -d db_name 
