#!/usr/bin/env python3
"""
Cliente de consola de la API de Trendy Lokura (requerimiento R6).

Usa solo la biblioteca estandar: no requiere instalar nada.

    python cliente/consulta_api.py
    python cliente/consulta_api.py http://otro-host:8080

Permite listar la entidad principal (productos), ejecutar el caso de uso
principal (registrar una venta) y ver el mensaje de error que devuelve la API
cuando algo falla.
"""

import json
import sys
import urllib.error
import urllib.request

BASE = sys.argv[1].rstrip("/") if len(sys.argv) > 1 else "http://localhost:8080"


def peticion(metodo, ruta, cuerpo=None):
    """Devuelve (codigo, datos). Nunca lanza: muestra el error de la API."""
    datos = json.dumps(cuerpo).encode("utf-8") if cuerpo is not None else None
    req = urllib.request.Request(BASE + ruta, data=datos, method=metodo)
    if datos is not None:
        req.add_header("Content-Type", "application/json")
    try:
        with urllib.request.urlopen(req, timeout=15) as resp:
            texto = resp.read().decode("utf-8")
            return resp.status, json.loads(texto) if texto else None
    except urllib.error.HTTPError as error:
        texto = error.read().decode("utf-8")
        try:
            return error.code, json.loads(texto)
        except json.JSONDecodeError:
            return error.code, texto
    except urllib.error.URLError as error:
        return 0, {"error": "No se pudo conectar con la API: " + str(error.reason)}


def mostrar_error(codigo, datos):
    """Muestra el mensaje comprensible que devuelve la API."""
    if isinstance(datos, dict):
        mensaje = datos.get("error", datos)
        restriccion = datos.get("constraint")
        print(f"\n  ERROR {codigo}: {mensaje}")
        if restriccion:
            print(f"  restricción: {restriccion}")
    else:
        print(f"\n  ERROR {codigo}: {datos}")


def listar_productos():
    codigo, datos = peticion("GET", "/api/productos")
    if codigo != 200:
        mostrar_error(codigo, datos)
        return
    if not datos:
        print("\n  No hay productos registrados.")
        return
    print(f"\n  {'ID':>4}  {'NOMBRE':<32} {'CATEG':>6} {'SEDE':>5} {'PRECIO':>12}")
    print("  " + "-" * 64)
    for p in datos:
        print(f"  {p['id_producto']:>4}  {p['nombre'][:32]:<32} "
              f"{p['id_categoria']:>6} {p['id_sede']:>5} {p['precio']:>12}")


def registrar_venta():
    print("\n  Registrar venta (una o varias líneas)")
    cedula = input("  Cédula del empleado: ").strip()
    cliente = input("  Cédula del cliente (6-15 dígitos): ").strip()

    lineas = []
    while True:
        texto = input("  ID de producto (vacío para terminar): ").strip()
        if not texto:
            break
        if not texto.isdigit():
            print("  El ID debe ser numérico.")
            continue
        descuento = input("  Descuento % (Enter = 0): ").strip() or "0"
        linea = {"id_producto": int(texto)}
        if descuento != "0":
            linea["descuento"] = float(descuento)
        lineas.append(linea)

    if not lineas:
        print("  Venta cancelada: no se indicó ninguna línea.")
        return

    codigo, datos = peticion("POST", "/api/ventas", {
        "id_empleado": cedula,
        "id_cliente": cliente,
        "lineas": lineas,
    })

    if codigo == 201:
        print(f"\n  Venta registrada con id_venta = {datos['id_venta']}")
        for linea in datos["lineas"]:
            print(f"    producto {linea['id_producto']:>4}   descuento {linea['descuento']}%")
        print("  El inventario de la sede del empleado quedó descontado.")
    else:
        mostrar_error(codigo, datos)
        print("  La venta NO se registró y el inventario no cambió.")


def listar_bajo_recompra():
    codigo, datos = peticion("GET", "/api/stock/bajo-recompra")
    if codigo != 200:
        mostrar_error(codigo, datos)
        return
    if not datos:
        print("\n  Ningún producto está por debajo de su punto de recompra.")
        return
    print(f"\n  {'PRODUCTO':<30} {'SEDE':<18} {'HAY':>5} {'PEDIR':>6}")
    print("  " + "-" * 62)
    for fila in datos:
        print(f"  {fila['nombre_producto'][:30]:<30} {fila['nombre_sede'][:18]:<18} "
              f"{fila['cantidad']:>5} {fila['cantidad_sugerida']:>6}")


def main():
    print("=" * 66)
    print(" Trendy Lokura - cliente de consola")
    print(" API:", BASE)
    print("=" * 66)

    while True:
        print("\n  1) Listar productos")
        print("  2) Registrar una venta")
        print("  3) Ver alertas de reposición")
        print("  4) Salir")
        opcion = input("\n  Opción: ").strip()

        if opcion == "1":
            listar_productos()
        elif opcion == "2":
            registrar_venta()
        elif opcion == "3":
            listar_bajo_recompra()
        elif opcion == "4":
            print("\n  Hasta luego.\n")
            return
        else:
            print("  Opción no válida.")


if __name__ == "__main__":
    main()
