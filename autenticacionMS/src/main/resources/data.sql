INSERT IGNORE INTO rol (nombre_rol)
VALUES ('VECINO'), ('CONDUCTOR');

-- INSERT IGNORE evita duplicar los roles cuando reinicies la aplicación. Después reinicia Autenticación y dime si inicia sin errores.