package com.audiobook.app.controller;

import com.audiobook.app.dto.request.BookRequest;
import com.audiobook.app.dto.response.BookResponse;
import com.audiobook.app.model.Book;
import com.audiobook.app.model.User;
import com.audiobook.app.enums.Role;
import com.audiobook.app.service.BookService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/books")
public class BookController {

	private final BookService bookService;

	public BookController(BookService bookService) {
		this.bookService = bookService;
	}

	@GetMapping
	public ResponseEntity<List<BookResponse>> findAll() {
		return ResponseEntity.ok(bookService.findAll().stream().map(this::toResponse).toList());
	}

	@GetMapping("/{id}")
	public ResponseEntity<BookResponse> findById(@PathVariable Long id) {
		return ResponseEntity.ok(toResponse(bookService.findById(id)));
	}

	@PostMapping
	public ResponseEntity<BookResponse> create(@Valid @RequestBody BookRequest request) {
		return ResponseEntity.status(201).body(toResponse(bookService.create(toBook(request))));
	}

	@PutMapping("/{id}")
	public ResponseEntity<BookResponse> update(@PathVariable Long id, @Valid @RequestBody BookRequest request) {
		return ResponseEntity.ok(toResponse(bookService.update(id, toBook(request))));
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> delete(@PathVariable Long id) {
		bookService.delete(id);
		return ResponseEntity.noContent().build();
	}

	@PostMapping("/{id}/audio")
	public ResponseEntity<BookResponse> uploadAudio(@PathVariable Long id,
											@RequestPart("file") MultipartFile file,
											@AuthenticationPrincipal User user) {
		if (user.getRole() != Role.ADMIN) {
			return ResponseEntity.status(403).build();
		}

		return ResponseEntity.ok(toResponse(bookService.uploadAudio(id, file)));
	}

	@PostMapping("/{id}/text")
	public ResponseEntity<BookResponse> uploadText(@PathVariable Long id,
										   @RequestPart("file") MultipartFile file,
										   @AuthenticationPrincipal User user) {
		if (user.getRole() != Role.ADMIN) {
			return ResponseEntity.status(403).build();
		}

		return ResponseEntity.ok(toResponse(bookService.uploadText(id, file)));
	}

	private Book toBook(BookRequest request) {
		Book book = new Book();
		book.setTitle(request.getTitle());
		book.setDurationSeconds(request.getDurationSeconds());
		book.setPremium(request.isPremium());
		return book;
	}

	private BookResponse toResponse(Book book) {
		BookResponse response = new BookResponse();
		response.setId(book.getId());
		response.setTitle(book.getTitle());
		response.setDurationSeconds(book.getDurationSeconds());
		response.setPremium(book.isPremium());
		response.setHasAudio(book.getAudioFileKey() != null);
		response.setHasText(book.getTextFileKey() != null);
		return response;
	}
}
