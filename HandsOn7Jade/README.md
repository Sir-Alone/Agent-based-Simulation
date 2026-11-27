# Hands-On 7: Sistema multiagente con JADE

Proyecto Java con tres agentes JADE que se comunican mediante mensajes ACL.

## Agentes

- `DecisorAgent`: lee `datos.properties` y enruta X/Y al agente predictivo o N (sin Y) al agente estocástico.
- `PredictivoAgent`: calcula regresión SLR, MLR o polinomial y genera cinco predicciones.
- `EstocasticoAgent`: simula tiempos uniformes mediante Transformada Inversa y estima la probabilidad de exceder `T_max`.

## Requisitos

- JDK instalado.
- JADE 4.6.0 (`jade.jar`) disponible en la carpeta raíz del proyecto.

## Compilar y ejecutar en Windows

Desde esta carpeta, coloca `jade.jar` junto al README y ejecuta en PowerShell:

```powershell
New-Item -ItemType Directory -Force bin | Out-Null
javac -encoding UTF-8 -cp jade.jar -d bin src\handsOn7\*.java
java -cp "jade.jar;bin" jade.Boot -gui -agents "decisor:handsOn7.DecisorAgent;predictivo:handsOn7.PredictivoAgent;estocastico:handsOn7.EstocasticoAgent"
```

El decisor lee `datos.properties` desde la carpeta actual. `datos_predictivos.properties` y `datos_estocasticos.properties` contienen entradas de ejemplo que puedes copiar a `datos.properties` antes de ejecutar.
