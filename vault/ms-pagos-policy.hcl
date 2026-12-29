# Menor privilegio: ms-pagos solo puede leer su propio secreto.
# En kv-v2 la política se escribe sobre secret/data/..., no sobre secret/...
path "secret/data/pagos/ms-pagos" {
  capabilities = ["read"]
}
