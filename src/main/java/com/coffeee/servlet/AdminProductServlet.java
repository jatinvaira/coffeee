package com.coffeee.servlet;

import com.coffeee.dao.ProductDAO;
import com.coffeee.model.Product;
import com.coffeee.util.ServletUtil;
import com.coffeee.util.ValidationUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.Part;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.sql.SQLException;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@WebServlet(urlPatterns = {"/admin/products", "/GetProductDetails.jsp", "/GetId.jsp", "/NewData.jsp"})
@MultipartConfig(maxFileSize = 2 * 1024 * 1024, maxRequestSize = 3 * 1024 * 1024)
public class AdminProductServlet extends HttpServlet {

    private static final Map<String, String> ALLOWED_IMAGE_TYPES = Map.of(
            "image/png", ".png",
            "image/jpeg", ".jpg",
            "image/webp", ".webp"
    );

    private final ProductDAO productDAO;

    public AdminProductServlet() {
        this(new ProductDAO());
    }

    public AdminProductServlet(ProductDAO productDAO) {
        this.productDAO = productDAO;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            request.setAttribute("products", productDAO.findAll("", ""));
            Optional<Integer> editId = ValidationUtil.parseIntInRange(request.getParameter("editId"), 1, Integer.MAX_VALUE);
            if (editId.isPresent()) {
                productDAO.findById(editId.get()).ifPresent(p -> request.setAttribute("editingProduct", p));
            }
            ServletUtil.consumeFlashMessages(request);
            request.getRequestDispatcher("/WEB-INF/views/admin-products.jsp").forward(request, response);
        } catch (SQLException e) {
            throw new ServletException("Unable to load products.", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = ValidationUtil.trim(request.getParameter("action"));

        try {
            switch (action) {
                case "create" -> handleCreate(request, response);
                case "update" -> handleUpdate(request, response);
                case "toggleAvailability" -> handleToggleAvailability(request, response);
                case "delete" -> handleDelete(request, response);
                default -> response.sendRedirect(request.getContextPath() + "/admin/products");
            }
        } catch (SQLException e) {
            throw new ServletException("Unable to update product catalog.", e);
        }
    }

    private void handleCreate(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException, ServletException {
        Optional<Product> productOpt = parseProductFromRequest(request, false);
        if (productOpt.isEmpty()) {
            ServletUtil.setFlashError(request, "Please fill all product fields with a valid positive price.");
            response.sendRedirect(request.getContextPath() + "/admin/products");
            return;
        }
        productDAO.create(productOpt.get());
        ServletUtil.setFlashSuccess(request, "Product added successfully.");
        response.sendRedirect(request.getContextPath() + "/admin/products");
    }

    private void handleUpdate(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException, ServletException {
        Optional<Product> productOpt = parseProductFromRequest(request, true);
        if (productOpt.isEmpty()) {
            ServletUtil.setFlashError(request, "Invalid product ID or fields. Price must be greater than 0.");
            response.sendRedirect(request.getContextPath() + "/admin/products");
            return;
        }
        if (productDAO.update(productOpt.get())) {
            ServletUtil.setFlashSuccess(request, "Product #" + productOpt.get().getProductId() + " updated.");
        } else {
            ServletUtil.setFlashError(request, "Product not found.");
        }
        response.sendRedirect(request.getContextPath() + "/admin/products");
    }

    private void handleToggleAvailability(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException {
        Optional<Integer> idOpt = ValidationUtil.parseIntInRange(request.getParameter("product_id"), 1, Integer.MAX_VALUE);
        boolean available = "true".equalsIgnoreCase(request.getParameter("available"));
        if (idOpt.isPresent() && productDAO.toggleAvailability(idOpt.get(), available)) {
            ServletUtil.setFlashSuccess(request,
                    "Product #" + idOpt.get() + (available ? " marked In Stock." : " marked Out of Stock."));
        }
        response.sendRedirect(request.getContextPath() + "/admin/products");
    }

    private void handleDelete(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException {
        Optional<Integer> idOpt = ValidationUtil.parseIntInRange(request.getParameter("product_id"), 1, Integer.MAX_VALUE);
        if (idOpt.isEmpty()) {
            ServletUtil.setFlashError(request, "Invalid product ID.");
        } else if (productDAO.delete(idOpt.get())) {
            ServletUtil.setFlashSuccess(request, "Product #" + idOpt.get() + " deleted.");
        } else {
            ServletUtil.setFlashError(request, "Product not found.");
        }
        response.sendRedirect(request.getContextPath() + "/admin/products");
    }

    private Optional<Product> parseProductFromRequest(HttpServletRequest request, boolean requireId)
            throws IOException, ServletException {
        int id = 0;
        if (requireId) {
            Optional<Integer> idOpt = ValidationUtil.parseIntInRange(request.getParameter("product_id"), 1, Integer.MAX_VALUE);
            if (idOpt.isEmpty()) {
                return Optional.empty();
            }
            id = idOpt.get();
        }

        String name = ValidationUtil.trim(request.getParameter("product_name"));
        String description = ValidationUtil.trim(request.getParameter("description"));
        Optional<BigDecimal> priceOpt = ValidationUtil.parsePositivePrice(request.getParameter("price"));
        String category = ValidationUtil.trim(request.getParameter("category"));
        boolean available = request.getParameter("is_available") == null
                || "true".equalsIgnoreCase(request.getParameter("is_available"))
                || "on".equalsIgnoreCase(request.getParameter("is_available"));

        if (ValidationUtil.isBlank(name) || ValidationUtil.isBlank(description) || priceOpt.isEmpty()) {
            return Optional.empty();
        }
        if (category.isEmpty()) {
            category = "Hot Coffee";
        }

        String imageUrl = handleUploadedImage(request).orElseGet(() -> {
            String customUrl = ValidationUtil.trim(request.getParameter("custom_image_url"));
            String presetUrl = ValidationUtil.trim(request.getParameter("image_url"));
            return ValidationUtil.sanitizeImagePath(customUrl.isEmpty() ? presetUrl : customUrl);
        });

        return Optional.of(new Product(id, name, description, priceOpt.get(), category, imageUrl, available));
    }

    private Optional<String> handleUploadedImage(HttpServletRequest request) throws IOException, ServletException {
        String contentType = request.getContentType();
        if (contentType == null || !contentType.toLowerCase().startsWith("multipart/")) {
            return Optional.empty();
        }
        Part filePart = request.getPart("imageFile");
        if (filePart == null || filePart.getSize() <= 0) {
            return Optional.empty();
        }
        String ext = ALLOWED_IMAGE_TYPES.get(filePart.getContentType());
        if (ext == null) {
            return Optional.empty();
        }
        Path uploadDir = UploadedImageServlet.getUploadDir();
        Files.createDirectories(uploadDir);
        String fileName = UUID.randomUUID() + ext;
        try (InputStream in = filePart.getInputStream()) {
            Files.copy(in, uploadDir.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);
        }
        return Optional.of("uploads/" + fileName);
    }
}
