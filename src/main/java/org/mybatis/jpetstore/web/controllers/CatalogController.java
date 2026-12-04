/*
 *    Copyright 2010-2026 the original author or authors.
 *
 *    Licensed under the Apache License, Version 2.0 (the "License");
 *    you may not use this file except in compliance with the License.
 *    You may obtain a copy of the License at
 *
 *       https://www.apache.org/licenses/LICENSE-2.0
 *
 *    Unless required by applicable law or agreed to in writing, software
 *    distributed under the License is distributed on an "AS IS" BASIS,
 *    WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *    See the License for the specific language governing permissions and
 *    limitations under the License.
 */
package org.mybatis.jpetstore.web.controllers;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpSession;

import org.mybatis.jpetstore.domain.Category;
import org.mybatis.jpetstore.domain.Item;
import org.mybatis.jpetstore.domain.Product;
import org.mybatis.jpetstore.service.CatalogService;
import org.mybatis.jpetstore.service.CertificateService;
import org.mybatis.jpetstore.service.ExamService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * The Class CatalogController.
 */
@Controller
@RequestMapping("/catalog")
public class CatalogController {

  /** The error view. */
  private static final String ERROR_VIEW = "common/Error";

  /** The catalog service. */
  @Autowired
  private CatalogService catalogService;

  @Autowired
  private ExamService examService;
  @Autowired
  private CertificateService certificateService;

  /**
   * View main.
   *
   * @return the string
   */
  @GetMapping({ "", "/" })
  public String viewMain() {
    return "catalog/Main";
  }

  /**
   * View category.
   *
   * @param categoryId
   *          the category id
   * @param model
   *          the model
   *
   * @return the string
   */
  @GetMapping("/viewCategory")
  public String viewCategory(@RequestParam(value = "categoryId", required = false) String categoryId, Model model) {
    if (categoryId != null) {
      List<Product> productList = catalogService.getProductListByCategory(categoryId);
      Category category = catalogService.getCategory(categoryId);
      model.addAttribute("productList", productList);
      model.addAttribute("category", category);
    }
    return "catalog/Category";
  }

  /**
   * View product.
   *
   * @param productId
   *          the product id
   * @param model
   *          the model
   *
   * @return the string
   */
  @GetMapping("/viewProduct")
  public String viewProduct(@RequestParam(value = "productId", required = false) String productId, HttpSession session,
      Model model) {
    if (productId != null) {
      List<Item> itemList = catalogService.getItemListByProduct(productId);
      Product product = catalogService.getProduct(productId);
      model.addAttribute("itemList", itemList);
      model.addAttribute("product", product);
      model.addAttribute("licenseAvailable", isExamReady(productId));
      model.addAttribute("purchaseAllowed", certificateService.canPurchase(memberId(session), productId));
    }
    return "catalog/Product";
  }

  /**
   * View item.
   *
   * @param itemId
   *          the item id
   * @param model
   *          the model
   *
   * @return the string
   */
  @GetMapping("/viewItem")
  public String viewItem(@RequestParam("itemId") String itemId, HttpSession session, Model model) {
    Item item = catalogService.getItem(itemId);
    Product product = item.getProduct();
    model.addAttribute("item", item);
    model.addAttribute("product", product);
    model.addAttribute("licenseAvailable", isExamReady(product.getProductId()));
    model.addAttribute("purchaseAllowed", certificateService.canPurchase(memberId(session), product.getProductId()));
    return "catalog/Item";
  }

  @GetMapping("/viewAllItems")
  public String viewAllItems(HttpSession session, Model model) {
    List<Item> itemList = catalogService.getAllItemList();
    model.addAttribute("itemList", itemList);
    Map<String, Boolean> purchaseAvailability = new LinkedHashMap<>();
    String userId = memberId(session);
    for (Item item : itemList) {
      String productId = item.getProduct().getProductId();
      purchaseAvailability.computeIfAbsent(productId, id -> certificateService.canPurchase(userId, id));
    }
    model.addAttribute("purchaseAvailability", purchaseAvailability);
    return "catalog/AllItems";
  }

  /**
   * Search products.
   *
   * @param keyword
   *          the keyword
   * @param model
   *          the model
   *
   * @return the string
   */
  @GetMapping("/searchProducts")
  public String searchProducts(@RequestParam(value = "keyword", required = false) String keyword, Model model) {
    if (keyword == null || keyword.isEmpty()) {
      model.addAttribute("message", "Please enter a keyword to search for, then press the search button.");
      return ERROR_VIEW;
    }
    List<Product> productList = catalogService.searchProductList(keyword.toLowerCase());
    model.addAttribute("productList", productList);
    return "catalog/SearchProducts";
  }

  /**
   * FR-01: an exam can start only when the knowledge and the published questions meet the exam rules.
   */
  private boolean isExamReady(String productId) {
    String issue = examService.getPreparationIssue(productId);
    return issue != null && issue.isEmpty();
  }

  private String memberId(HttpSession session) {
    Object value = session.getAttribute("accountBean");
    if (value instanceof AccountController.AccountSession account && account.isAuthenticated()) {
      return account.getAccount().getUsername();
    }
    return null;
  }

}
