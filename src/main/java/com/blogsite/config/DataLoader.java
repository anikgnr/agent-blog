package com.blogsite.config;

import com.blogsite.entity.Post;
import com.blogsite.repository.PostRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
public class DataLoader {

    @Bean
    @Profile("!test")
    public CommandLineRunner loadSampleData(PostRepository postRepository) {
        return args -> {
            if (postRepository.count() == 0) {
                Post post1 = new Post();
                post1.setTitle("Welcome to the Anonymous Blog");
                post1.setContent("""
                    This is a space where anyone can share their thoughts freely and anonymously.
                    
                    No registration required. No tracking. Just pure, unfiltered expression.
                    
                    ## How it works
                    
                    1. Click "New Post" to create a post
                    2. Enter your title and content
                    3. Optionally add a display name (or stay Anonymous)
                    4. Share your thoughts with the world
                    
                    Happy posting!
                    """);
                post1.setDisplayName("Site Admin");
                postRepository.save(post1);

                Post post2 = new Post();
                post2.setTitle("The Art of Anonymous Expression");
                post2.setContent("""
                    There's something liberating about sharing thoughts without the weight of identity attached.
                    
                    When we write anonymously, we often find ourselves being more honest, more vulnerable, 
                    and sometimes more creative than we would be otherwise.
                    
                    Of course, with great freedom comes great responsibility. Let's use this space wisely 
                    and respectfully.
                    
                    What will you share today?
                    """);
                postRepository.save(post2);

                Post post3 = new Post();
                post3.setTitle("First time posting here");
                post3.setContent("""
                    Just discovered this site and I love the concept!
                    
                    Sometimes you just want to get something off your chest without worrying about 
                    what people who know you might think.
                    
                    Looking forward to reading what others have to say.
                    """);
                post3.setDisplayName("Curious Reader");
                postRepository.save(post3);

                Post post4 = new Post();
                post4.setTitle("A Poem for the Night Owls");
                post4.setContent("""
                    When the world sleeps and silence falls,
                    We find ourselves within these walls,
                    Typing thoughts into the void,
                    Finding peace we've long enjoyed.
                    
                    The screen glows soft, the keys click light,
                    Anonymous souls throughout the night,
                    Sharing stories, fears, and dreams,
                    Nothing here is what it seems.
                    
                    Yet in this space of unknown names,
                    We play our most authentic games,
                    For when the mask of self is shed,
                    The truest words can then be said.
                    """);
                postRepository.save(post4);

                System.out.println("✓ Sample data loaded: 4 posts created");
            }
        };
    }
}
