# LABORATORIO HALCÓN - Gestion de recursos

# "Archivador"
inventario_recursos = []

print("Bienvenido a Laboratorio Halcón, ¿En busca de algun recurso?")

# Estructura repetitiva: "Bucle para mantener el menú activo"
while True:
    print("\n--- MENÚ PRINCIPAL ---")
    print("1. Registrar recurso")
    print("2. Inventario")
    print("3. Salir")
    
    opcion = input("Seleccione una opción (1-3): ")

    if opcion == "1":
        print("\n--- REGISTRO DE UN RECURSO NUEVO ---")
        
        # Entradas de datos
        id_recurso = input("Ingrese el ID del recurso (ej. Recurso_01): ").strip()
        nombre = input("Ingrese el nombre del recurso: ").strip()
        cantidad_str = input("Ingrese la cantidad disponible: ").strip()
        
        # Validación de reglas
        # 1. Validamos que el ID y el nombre no se encuentren vacíos
        if id_recurso == "" or nombre == "":
            print(" Error: El ID y el nombre se encuentran vacios, porfavor ingrese valores válidos.")
            
        # 2. Validamos que la cantidad sea un número mayor a cero
        elif cantidad_str.isdigit() and int(cantidad_str) > 0:
            # Una vez validados, creamos un diccionario 
            nuevo_recurso = {
                "ID": id_recurso,
                "Nombre": nombre,
                "Cantidad": int(cantidad_str)
            }
            # Guardamos la ficha en nuestro archivador
            inventario_recursos.append(nuevo_recurso)
            print(f" Recurso '{nombre}' registrado exitosamente.")
            
        else:
            print(" Error: La cantidad debe ser un número entero mayor a cero.")

    elif opcion == "2":
        print("\n--- INVENTARIO ---")
        
        # Verificacion de datos
        if len(inventario_recursos) == 0:
            print("El inventario se encuentra vacío. Aún no hay recursos registrados.")
        else:
            # Bucle para ver y mostrar registros
            for recurso in inventario_recursos:
                print(f"ID: {recurso['ID']} | Nombre: {recurso['Nombre']} | Cantidad: {recurso['Cantidad']}")
            
            # Resumen de recursos
            print(f"\n📊 RESUMEN: Total de recursos registrados: {len(inventario_recursos)}")

    elif opcion == "3":
        print("FINALIZANDO... ¡Hasta luego! :) ")
        break 
        
    else:
        print(" Opción inválida. Por favor, elija 1, 2 o 3.")