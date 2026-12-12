<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <title>Manage Products — Coffeee Admin</title>
  <jsp:include page="/WEB-INF/views/fragments/head.jsp" />
</head>
<body>
  <jsp:include page="/WEB-INF/views/fragments/header_admin.jsp" />

  <section class="page-section">
    <div class="section-header" style="margin-bottom: 2.6rem;">
      <span class="section-eyebrow">Admin Portal</span>
      <h1 class="section-title">Manage Menu Products</h1>
    </div>
    <jsp:include page="/WEB-INF/views/fragments/flash.jsp" />

    <div class="panel-container">
      <div class="card-panel">
        <c:choose>
          <c:when test="${not empty editingProduct}">
            <h2>Edit Product #<c:out value="${editingProduct.productId}" /></h2>
            <form action="${pageContext.request.contextPath}/admin/products?_csrf=${csrfToken}" method="post" enctype="multipart/form-data" class="styled-form">
              <input type="hidden" name="action" value="update" />
              <input type="hidden" name="product_id" value="${editingProduct.productId}" />
              <input type="text" name="product_name" class="box" placeholder="Product Name" value="<c:out value='${editingProduct.productName}' />" required />
              <input type="text" name="description" class="box" placeholder="Description" value="<c:out value='${editingProduct.description}' />" required />
              <input type="number" name="price" class="box" placeholder="Price (₹)" step="0.01" min="1" value="${editingProduct.price}" required />
              <select name="category" class="box">
                <option value="Hot Coffee" ${editingProduct.category == 'Hot Coffee' ? 'selected' : ''}>Hot Coffee</option>
                <option value="Iced Coffee" ${editingProduct.category == 'Iced Coffee' ? 'selected' : ''}>Iced Coffee</option>
                <option value="Specialty" ${editingProduct.category == 'Specialty' ? 'selected' : ''}>Specialty</option>
                <option value="Snacks" ${editingProduct.category == 'Snacks' ? 'selected' : ''}>Snacks</option>
              </select>
              <label class="form-label">Preset Image Icon</label>
              <select name="image_url" class="box">
                <c:forEach var="i" begin="1" end="6">
                  <c:set var="imgPath" value="image/menu-${i}.png" />
                  <option value="${imgPath}" ${editingProduct.imageUrl == imgPath ? 'selected' : ''}>Menu Icon ${i} (${imgPath})</option>
                </c:forEach>
                <c:if test="${not fn:startsWith(editingProduct.imageUrl, 'image/menu-')}">
                  <option value="<c:out value='${editingProduct.imageUrl}' />" selected>Current (<c:out value="${editingProduct.imageUrl}" />)</option>
                </c:if>
              </select>
              <label class="form-label" for="custom_image_url_edit">Or Image URL</label>
              <input type="text" id="custom_image_url_edit" name="custom_image_url" class="box" placeholder="https://... (optional)" />
              <label class="form-label" for="imageFileEdit">Or Upload Image (PNG/JPG/WEBP, max 2MB)</label>
              <input type="file" id="imageFileEdit" name="imageFile" accept="image/png,image/jpeg,image/webp" class="box" />
              <label style="font-size: 1.4rem; display: flex; gap: 0.8rem; align-items: center; margin: 0.6rem 0;">
                <input type="checkbox" name="is_available" value="true" ${editingProduct.available ? 'checked' : ''} /> In Stock / Available
              </label>
              <div class="inline-actions">
                <button type="submit" class="btn">Save Changes</button>
                <a href="${pageContext.request.contextPath}/admin/products" class="btn">Cancel</a>
              </div>
            </form>
          </c:when>
          <c:otherwise>
            <h2>Add New Product</h2>
            <form action="${pageContext.request.contextPath}/admin/products?_csrf=${csrfToken}" method="post" enctype="multipart/form-data" class="styled-form">
              <input type="hidden" name="action" value="create" />
              <input type="text" name="product_name" class="box" placeholder="Product Name" required />
              <input type="text" name="description" class="box" placeholder="Description" required />
              <input type="number" name="price" class="box" placeholder="Price (₹)" step="0.01" min="1" required />
              <select name="category" class="box">
                <option value="Hot Coffee">Hot Coffee</option>
                <option value="Iced Coffee">Iced Coffee</option>
                <option value="Specialty">Specialty</option>
                <option value="Snacks">Snacks</option>
              </select>
              <label class="form-label">Preset Image Icon</label>
              <select name="image_url" class="box">
                <c:forEach var="i" begin="1" end="6">
                  <option value="image/menu-${i}.png">Menu Icon ${i} (image/menu-${i}.png)</option>
                </c:forEach>
              </select>
              <label class="form-label" for="custom_image_url">Or External Image URL</label>
              <input type="text" id="custom_image_url" name="custom_image_url" class="box" placeholder="https://... (optional)" />
              <label class="form-label" for="imageFile">Or Upload Image (PNG/JPG/WEBP, max 2MB)</label>
              <input type="file" id="imageFile" name="imageFile" accept="image/png,image/jpeg,image/webp" class="box" />
              <button type="submit" class="btn">Add Product</button>
            </form>
          </c:otherwise>
        </c:choose>
      </div>

      <div class="card-panel">
        <h2>Current Catalog</h2>
        <table class="data-table">
          <thead>
            <tr>
              <th>ID</th>
              <th>Image</th>
              <th>Name</th>
              <th>Category</th>
              <th>Price</th>
              <th>Stock</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            <c:forEach var="p" items="${products}">
              <c:set var="resolvedImg" value="${fn:startsWith(p.imageUrl, 'http') ? p.imageUrl : pageContext.request.contextPath.concat('/').concat(p.imageUrl)}" />
              <tr>
                <td>#<c:out value="${p.productId}" /></td>
                <td><img src="<c:out value='${resolvedImg}' />" alt="<c:out value='${p.productName}' />" style="height: 4rem;" /></td>
                <td><strong><c:out value="${p.productName}" /></strong><br /><small><c:out value="${p.description}" /></small></td>
                <td><c:out value="${p.category}" /></td>
                <td>₹<fmt:formatNumber value="${p.price}" minFractionDigits="2" maxFractionDigits="2" /></td>
                <td>
                  <form action="${pageContext.request.contextPath}/admin/products" method="post">
                    <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}' />" />
                    <input type="hidden" name="action" value="toggleAvailability" />
                    <input type="hidden" name="product_id" value="${p.productId}" />
                    <input type="hidden" name="available" value="${not p.available}" />
                    <button type="submit" class="status-pill ${p.available ? 'status-Confirmed' : 'status-Cancelled'}" style="cursor: pointer;">
                      ${p.available ? 'In Stock' : 'Out of Stock'}
                    </button>
                  </form>
                </td>
                <td>
                  <div class="inline-actions">
                    <a href="${pageContext.request.contextPath}/admin/products?editId=${p.productId}" class="btn btn-sm">Edit</a>
                    <form action="${pageContext.request.contextPath}/admin/products" method="post" onsubmit="return confirm('Delete this product?')">
                      <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}' />" />
                      <input type="hidden" name="action" value="delete" />
                      <input type="hidden" name="product_id" value="${p.productId}" />
                      <button type="submit" class="btn btn-sm btn-danger">Delete</button>
                    </form>
                  </div>
                </td>
              </tr>
            </c:forEach>
          </tbody>
        </table>
      </div>
    </div>
  </section>

  <jsp:include page="/WEB-INF/views/fragments/footer.jsp" />
</body>
</html>
