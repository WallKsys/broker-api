# Enunciado del problema

> Planteo de partida del proyecto, escrito antes del análisis funcional. Las reglas `R-xx` del
> [análisis funcional](../analisis-funcional.md) citan este documento. El esquema y los datos de partida están en
> [`database.sql`](database.sql).

## Qué se construye

Una API REST para un broker de inversiones que opera acciones del mercado argentino en pesos. El núcleo son tres
funcionalidades:

- **Portfolio:** devuelve el valor total de la cuenta del usuario, los pesos disponibles para operar y las posiciones
  que tiene. De cada posición informa la cantidad de acciones, su valor de mercado en pesos y el rendimiento total
  (%).
- **Búsqueda de activos:** devuelve los instrumentos del mercado que coinciden con la búsqueda, por ticker, por
  nombre o por ambos.
- **Envío de órdenes:** permite comprar o vender un activo con órdenes `MARKET` o `LIMIT`. Toda orden queda grabada
  en la tabla `orders` con el estado y valores correspondientes.

También conviene ofrecer una colección de pedidos de ejemplo para invocar la API.

## Reglas de negocio

- Los precios de los activos están en pesos. No hace falta simular el mercado.
- Una orden indica la cantidad exacta de acciones o un monto total en pesos. Con un monto, se calcula la cantidad
  máxima de acciones enteras que alcanza: no hay fracciones de acciones.
- El atributo `side` indica si la orden es de compra (`BUY`) o de venta (`SELL`).
- Una orden `MARKET` no lleva precio: se ejecuta de inmediato al último precio (`close`) y queda `FILLED`.
- Una orden `LIMIT` lleva el precio al que el usuario quiere operar y queda `NEW`.
- Estados de una orden:
  - `NEW`: una orden límite enviada al mercado.
  - `FILLED`: una orden ejecutada.
  - `REJECTED`: una orden que no cumple los requisitos, por ejemplo por un monto mayor al disponible.
  - `CANCELLED`: una orden cancelada por el usuario. Solo se cancelan órdenes `NEW`.
- Si la orden supera lo disponible se guarda `REJECTED`. En una compra se validan los pesos; en una venta, las
  acciones.
- Los depósitos y retiros se modelan como órdenes con side `CASH_IN` y `CASH_OUT`.
- Cuando una orden se ejecuta, las posiciones del usuario tienen que reflejarlo.
- La tenencia y los pesos disponibles se calculan con todos los movimientos pertinentes de `orders`, usando la
  columna `size`.
- El efectivo (ARS) es un instrumento de tipo `MONEDA`.
- La tabla `marketdata` tiene los precios de los dos últimos días de cada instrumento. `close` es el último precio;
  el retorno diario se calcula con `close` y `previousClose`.
- El valor de mercado, el rendimiento y la cantidad de cada posición se calculan con las órdenes `FILLED` de ese
  activo.

## Requisitos técnicos

- Al menos un test funcional del envío de órdenes.
- La autenticación de usuarios queda fuera del alcance.
- Toda suposición o decisión de diseño relevante queda documentada.

## Base de datos de partida

[`database.sql`](database.sql) crea estas tablas con datos de ejemplo:

- **users:** id, email, accountNumber
- **instruments:** id, ticker, name, type
- **orders:** id, instrumentId, userId, side, size, price, type, status, datetime
- **marketdata:** id, instrumentId, high, low, open, close, previousClose, datetime

Es un modelo funcional pero básico. Se puede modificar o ampliar para mejorar el rendimiento, optimizar consultas o
por otra razón técnica, siempre que cada cambio quede justificado en la documentación.
