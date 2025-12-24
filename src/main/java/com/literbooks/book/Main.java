package com.literbooks.book;

import com.google.gson.JsonObject;
import com.literbooks.book.dto.BookDTO;
import com.literbooks.book.mapper.BookMapper;
import com.literbooks.book.model.Book;
import com.literbooks.book.service.BookService;
import com.literbooks.book.service.ConsumeAPI;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

@Component
public class Main {

    private final BookService service;
    BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));

    public Main(BookService service) {
        this.service = service;
    }

    public void showMenu() throws InterruptedException, IOException {
        int option = 1;
        while (option != 0){
            System.out.println("Enter the option: ");

            option = Integer.parseInt(reader.readLine());
            switch (option){
                case 1:
                    getDatas();
            }
        }
    }

    private void getDatas(){
        ConsumeAPI consumeAPI = new ConsumeAPI();
        JsonObject jsonBook = consumeAPI.fetchAsObject("1/");
        BookDTO dto = BookMapper.toDto(jsonBook);

        service.saveBookFromDto(dto);
        System.out.println("success");
    }
}
