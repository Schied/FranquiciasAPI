# Franchises API

API REST para gestionar **Franquicias**, **Sucursales** y **Productos**.

## Requisitos
- **Java 17**
- **Docker** y **Docker Compose**
- **Maven**

## Ejecución


### 1. Compilar / empaquetar (build)
```bash
mvn clean package
```
### 2. Levantar backend + base de datos (Docker)
```bash
docker-compose up --build
```

API disponible en:
http://localhost:8080/api/v1

---

# Endpoints

## Crear franquicia
POST /api/v1/franchises
curl -X POST "http://localhost:8080/api/v1/franchises" \
-H "Content-Type: application/json" \
-d '{"name":"Franquicia A"}'

## Actualizar nombre de franquicia
PATCH /api/v1/franchises/{id}/name
curl -X PATCH "http://localhost:8080/api/v1/franchises/52f14/name" \
-H "Content-Type: application/json" \
-d '{"name":"Nueva Franquicia"}'

## Crear sucursal
POST /api/v1/franchises/{id}/branches
curl -X POST "http://localhost:8080/api/v1/franchises/52f14/branches" \
-H "Content-Type: application/json" \
-d '{"name":"Sucursal 2"}'

## Actualizar nombre sucursal
PATCH /api/v1/franchises/{fid}/branches/{bid}/name
curl -X PATCH "http://localhost:8080/api/v1/franchises/52f14/branches/b479/name" \
-H "Content-Type: application/json" \
-d '{"name":"Sucursal Actualizada"}'

## Crear producto
POST /api/v1/franchises/{fid}/branches/{bid}/products
curl -X POST "http://localhost:8080/api/v1/franchises/52f14/branches/b479/products" \
-H "Content-Type: application/json" \
-d '{"name":"Producto X", "stock":25}'

## Actualizar nombre producto
PATCH /api/v1/franchises/{fid}/branches/{bid}/products/{pid}/name
curl -X PATCH "http://localhost:8080/api/v1/franchises/52f14/branches/b479/products/7ab5/name" \
-H "Content-Type: application/json" \
-d '{"name":"Producto Nuevo"}'

## Actualizar stock
PATCH /api/v1/franchises/{fid}/branches/{bid}/products/{pid}/stock
curl -X PATCH "http://localhost:8080/api/v1/franchises/52f14/branches/b479/products/7ab5/stock" \
-H "Content-Type: application/json" \
-d '{"operation":"increment","value":5}'

## Eliminar producto
DELETE /api/v1/franchises/{fid}/branches/{bid}/products/{pid}
curl -X DELETE "http://localhost:8080/api/v1/franchises/52f14/branches/b479/products/7ab5"

## Obtener productos con más stock por sucursal para una franquicia puntual
GET /api/v1/franchises/{fid}/top-products
"http://localhost:8080/api/v1/franchises/52f14/top-products"