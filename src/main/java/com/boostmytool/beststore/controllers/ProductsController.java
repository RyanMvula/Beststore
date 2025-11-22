package com.boostmytool.beststore.controllers;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Date;
import java.util.*;
//import java.sql.Date;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.*;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.boostmytool.beststore.models.Product;
import com.boostmytool.beststore.models.ProductsDto;
import com.boostmytool.beststore.services.ProductsRepository;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/products")
public class ProductsController {
	@Autowired
	private ProductsRepository repo;
	
	@GetMapping({"","/"})
	public String showProductList(Model model) {
		List<Product>products = repo.findAll(Sort.by(Sort.Direction.DESC,"id"));
		model.addAttribute("products",products);
		return "products/index";
	}
	
	@GetMapping("/create")
	public String showCreatePage(Model model) {
		ProductsDto productsDto = new ProductsDto();
		model.addAttribute("productsDto", productsDto);
		return "products/CreateProduct";
	}	
	
	@PostMapping("/create")
	public String createProduct(@Valid @ModelAttribute ProductsDto productsDto,BindingResult result) {
		
		if(productsDto.getImageFile().isEmpty()) {
			result.addError(new FieldError("productsDto","imageFile","The file is missing"));
		}
		
		if(result.hasErrors()) {
			return "products/CreateProduct";
		}
		
		//Save file image
		MultipartFile image = productsDto.getImageFile();
		Date createdAt = new Date();
		String storageFileName = createdAt.getTime() + "_" + image.getOriginalFilename();
		
		try {
			String uploadDir = "public/images/";
			Path uploadPath = (Path) Paths.get(uploadDir);
			
			if(!Files.exists(uploadPath)) {
				Files.createDirectories(uploadPath);
			}
			
			try (InputStream inputStream = image.getInputStream()){
				Files.copy(inputStream, Paths.get(uploadDir + storageFileName), StandardCopyOption.REPLACE_EXISTING);	
				
			}
			
		}catch(Exception ex) {
			System.out.println("Exception: " + ex.getMessage()); 
		}
		
		Product product = new Product();
		product.setName(productsDto.getName());
		product.setBrand(productsDto.getBrand());
		product.setCategory(productsDto.getCategory());
		product.setPrice(productsDto.getPrice());
		product.setDescription(productsDto.getDescription());
		product.setCreatedAt(createdAt);
		product.setImageFileName(storageFileName);
		
		repo.save(product);
		
		return "redirect:/products";
	}
	
	@GetMapping("/edit")
	public String showEditPage(Model model, @RequestParam int id) {
		
		try {
			
			Product product = repo.findById(id).get();
			model.addAttribute("product", product);
			
			ProductsDto productDto = new ProductsDto();
			productDto.setName(product.getName());
			productDto.setBrand(product.getBrand());
			productDto.setCategory(product.getCategory());
			productDto.setPrice(product.getPrice());
			productDto.setDescription(product.getDescription());
			
			model.addAttribute("productsDto", productDto);
			
		}catch(Exception ex){
			System.out.println("Exception: " + ex.getMessage());
			return "redirect:/products";
		}
		
		return "products/EditProduct";
	}
	
	@PostMapping("/edit")
	public String updateProduct(Model model,@RequestParam int id,@Valid @ModelAttribute ProductsDto productDto,BindingResult result) {
		
		try {
			Product product = repo.findById(id).get();
			model.addAttribute("product",product);
			
			if (result.hasErrors()) {
				return "products/Editproduct";
			}
			
			if(!productDto.getImageFile().isEmpty()) {
				
				String uploadDir = "public/images/";
				Path oldImagePath = Paths.get(uploadDir + product.getImageFileName());
				
				try {
					Files.delete(oldImagePath);
				}catch(Exception ex) {
					System.out.println("Exception: "+ ex.getMessage());
				}
				
				//Save new image file
				MultipartFile image = productDto.getImageFile();
				Date createdAt = new Date();
				
				String storageFileName = createdAt.getTime() + "_" + image.getOriginalFilename();
				
				try(InputStream inputStream = image.getInputStream()){
					Files.copy(inputStream, Paths.get(uploadDir + storageFileName),StandardCopyOption.REPLACE_EXISTING);
				}
				product.setImageFileName(storageFileName);
			}
			
			product.setName(productDto.getName());
			product.setBrand(productDto.getBrand());
			
			
		}catch(Exception ex) {
			System.out.println("Exception: " + ex.getMessage());
		}
		
		return "redirect:/products";
	}
}
