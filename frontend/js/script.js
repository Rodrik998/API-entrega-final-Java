document.addEventListener("DOMContentLoaded", () => {
  fetch("http://localhost:8080/api/productos")
    .then((response) => {
      if (!response.ok) {
        throw new Error("No se pudieron obtener los productos");
      }
      return response.json();
    })
    .then((productos) => {
      cargarProductos(productos);
    })
    .catch((error) => {
      console.error("Error al obtener productos:", error);
      alert("No se pudieron cargar los productos. Verificá que la API esté funcionando.");
    });

  function cargarProductos(data) {
    const productosContainer = document.getElementById("productos-container");
    productosContainer.innerHTML = "";

    data.forEach((producto) => {
      const shortDescription =
        producto.descripcion.split(" ").slice(0, 5).join(" ") + "...";

      productosContainer.innerHTML += `
        <div class="card">
          <img src="${producto.imagenUrl}" class="card-img-top" alt="${producto.nombre}">
          <div class="card-body">
            <h5 class="card-title">${producto.nombre}</h5>
            <p class="card-text short-description">${shortDescription}</p>
            <p class="card-text full-description" style="display: none;">
              ${producto.descripcion}
            </p>
            <button class="btn btn-link" onclick="toggleDescription(this)">Ver descripción</button>
            <p class="card-text">Precio: $${producto.precio}</p>
            <p class="card-text">Stock disponible: ${producto.stock}</p>
            <button class="btn btn-primary"
              onclick="addToCart(${producto.id}, '${producto.imagenUrl}', '${producto.nombre}', ${producto.precio}, ${producto.stock}, this)">
              Agregar al carrito
            </button>
          </div>
        </div>
      `;
    });
  }

  window.addToCart = function (id, image, title, price, stock, button) {
    let cart = JSON.parse(localStorage.getItem("cart")) || [];

    let existingProduct = cart.find((product) => product.id === id);

    if (existingProduct) {
      if (existingProduct.quantity >= stock) {
        alert("No hay más stock disponible de este producto.");
        return;
      }

      existingProduct.quantity++;
    } else {
      if (stock <= 0) {
        alert("Este producto no tiene stock disponible.");
        return;
      }

      cart.push({ id, image, title, price, stock, quantity: 1 });
    }

    localStorage.setItem("cart", JSON.stringify(cart));
    updateCartUI();

    button.textContent = "Agregado";
    button.disabled = true;

    setTimeout(() => {
      button.textContent = "Agregar al carrito";
      button.disabled = false;
    }, 1000);
  };

  window.toggleDescription = function (button) {
    const shortDescription = button.previousElementSibling;
    const fullDescription = shortDescription.nextElementSibling;
    if (fullDescription.style.display === "none") {
      fullDescription.style.display = "block";
      shortDescription.style.display = "none";
      button.textContent = "Ocultar descripción";
    } else {
      fullDescription.style.display = "none";
      shortDescription.style.display = "block";
      button.textContent = "Ver descripción";
    }
  };

  // FUNCIÓN UPDATECARTUI PARA MOSTRAR TARJETAS
  function updateCartUI() {
    const cart = JSON.parse(localStorage.getItem("cart")) || [];
    const carritoItems = document.getElementById("carrito-items");
    carritoItems.innerHTML = "";
    let total = 0;

    if (cart.length === 0) {
      carritoItems.innerHTML =
        '<li class="text-center text-muted w-100">Tu carrito está vacío</li>';
      document.getElementById("realizar-compra").disabled = true;
    } else {
      document.getElementById("realizar-compra").disabled = false;

      cart.forEach((item) => {
        const cartItemHTML = `
          <li class="cart-item">
            <img src="${item.image}" alt="${item.title}">
            <div class="card-body">
              <h6 class="card-title">${item.title}</h6>
            <div class="d-flex align-items-center gap-2">
              <span>Cantidad:</span>
              <button class="btn btn-sm btn-secondary"
                onclick="changeCartQuantity(${item.id}, -1)">−</button>
              <strong>${item.quantity}</strong>
              <button class="btn btn-sm btn-secondary"
                onclick="changeCartQuantity(${item.id}, 1)">+</button>
            </div>
              <p class="card-text">Precio unitario: ${item.price}</p>
              <p class="card-text">Subtotal: <strong>${(
                item.price * item.quantity
              ).toFixed(2)}</strong></p>
              <button class="btn btn-sm btn-danger" onclick="removeFromCart(${
                item.id
              })">
                Eliminar
              </button>
            </div>
          </li>
        `;
        carritoItems.innerHTML += cartItemHTML;
        total += item.price * item.quantity;
      });
    }

    document.getElementById("carrito-total").textContent = total.toFixed(2);
    document.getElementById("cart-counter").textContent = cart.reduce(
      (sum, item) => sum + item.quantity,
      0
    );
  }

  // FUNCIONES PARA MODIFICAR CANTIDADES DESDE EL CARRITO

  window.changeCartQuantity = function (id, change) {
    let cart = JSON.parse(localStorage.getItem("cart")) || [];

    let product = cart.find((item) => item.id === id);

    if (!product) return;

    if (change > 0 && product.quantity >= product.stock) {
      alert("No hay más stock disponible de este producto.");
      return;
    }

    product.quantity += change;

    if (product.quantity <= 0) {
      cart = cart.filter((item) => item.id !== id);
    }

    localStorage.setItem("cart", JSON.stringify(cart));
    updateCartUI();
  };

  // FUNCIÓN PARA ELIMINAR PRODUCTOS INDIVIDUALES
  window.removeFromCart = function (id) {
    let cart = JSON.parse(localStorage.getItem("cart")) || [];
    cart = cart.filter((item) => item.id !== id);
    localStorage.setItem("cart", JSON.stringify(cart));
    updateCartUI();
  };

  document.getElementById("vaciar-carrito").addEventListener("click", () => {
      localStorage.removeItem("cart");
      updateCartUI();
  });

  // FUNCIONALIDAD PARA REALIZAR COMPRA
// FUNCIONALIDAD PARA REALIZAR COMPRA
  document.getElementById("realizar-compra").addEventListener("click", async () => {
    const cart = JSON.parse(localStorage.getItem("cart")) || [];

    if (cart.length === 0) {
      alert("Tu carrito está vacío");
      return;
    }

    const total = cart.reduce(
      (sum, item) => sum + item.price * item.quantity,
      0
    );

    const pedido = {
      usuarioId: 1,
      lineas: cart.map((item) => ({
        productoId: item.id,
        cantidad: item.quantity
      }))
    };

    try {
      const response = await fetch("http://localhost:8080/api/pedidos", {
        method: "POST",
        headers: {
          "Content-Type": "application/json"
        },
        body: JSON.stringify(pedido)
      });

      const resultado = await response.json();

      if (!response.ok) {
        throw new Error(resultado.mensaje || "No se pudo realizar el pedido");
      }

      document.getElementById("modal-total").textContent = total.toFixed(2);

      const modal = new bootstrap.Modal(
        document.getElementById("compraExitosaModal")
      );
      modal.show();

      localStorage.removeItem("cart");
      updateCartUI();

    } catch (error) {
      alert("No se pudo realizar la compra: " + error.message);
      console.error("Error al realizar el pedido:", error);
    }
  });

  updateCartUI();
});
