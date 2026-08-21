package com.product.service;

import com.product.entity.User;
import com.product.dao.UserRepository;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Optional;
import java.util.UUID;

@Service
public class UserService {


    // =====================================================
    // USER REPOSITORY
    // =====================================================

    private final UserRepository userRepository;


    // =====================================================
    // GOOGLE CLIENT ID
    // application.properties
    // =====================================================

    @Value("${google.client.id}")
    private String googleClientId;


    // =====================================================
    // CONSTRUCTOR
    // =====================================================

    public UserService(
            UserRepository userRepository
    ) {

        this.userRepository =
                userRepository;

    }



    // =====================================================
    // SIGN UP
    // EXISTING CODE - UNCHANGED
    // =====================================================

    public String signup(
            User user
    ) {


        // =====================================================
        // CHECK IF EMAIL ALREADY EXISTS
        // =====================================================

        Optional<User> existingUser =
                userRepository
                .findByEmail(
                    user.getEmail()
                );


        if (existingUser.isPresent()) {

            return "Email already registered";

        }



        // =====================================================
        // SAVE NEW USER
        // =====================================================

        userRepository.save(
            user
        );


        return "Registration successful";

    }



    // =====================================================
    // NORMAL EMAIL + PASSWORD SIGN IN
    // EXISTING CODE - UNCHANGED
    // =====================================================

    public User signin(

            String email,

            String password

    ) {


        // =====================================================
        // FIND USER BY EMAIL
        // =====================================================

        Optional<User> user =
                userRepository
                .findByEmail(
                    email
                );


        // =====================================================
        // CHECK USER + PASSWORD
        // =====================================================

        if (user.isPresent()) {


            if (
                user.get()
                    .getPassword()
                    .equals(password)
            ) {

                return user.get();

            }

        }



        // =====================================================
        // LOGIN FAILED
        // =====================================================

        throw new RuntimeException(
            "Invalid email or password"
        );

    }



    // =====================================================
    // GOOGLE / GMAIL SIGN IN
    // =====================================================

    public User googleSignin(

            String credential

    ) {


        try {


            // =====================================================
            // CHECK GOOGLE CREDENTIAL
            // =====================================================

            if (
                credential == null
                ||
                credential.trim().isEmpty()
            ) {

                throw new RuntimeException(
                    "Google credential is missing"
                );

            }



            // =====================================================
            // CHECK GOOGLE CLIENT ID
            // =====================================================

            if (
                googleClientId == null
                ||
                googleClientId.trim().isEmpty()
                ||
                googleClientId.equals(
                    "YOUR_GOOGLE_CLIENT_ID"
                )
            ) {

                throw new RuntimeException(
                    "Google Client ID is not configured"
                );

            }



            // =====================================================
            // CREATE GOOGLE TOKEN VERIFIER
            // =====================================================

            GoogleIdTokenVerifier verifier =

                new GoogleIdTokenVerifier.Builder(

                    GoogleNetHttpTransport
                        .newTrustedTransport(),

                    GsonFactory
                        .getDefaultInstance()

                )

                .setAudience(

                    Collections.singletonList(
                        googleClientId
                    )

                )

                .build();



            // =====================================================
            // VERIFY GOOGLE CREDENTIAL
            // =====================================================

            GoogleIdToken idToken =

                verifier.verify(
                    credential
                );



            // =====================================================
            // CHECK IF TOKEN IS VALID
            // =====================================================

            if (
                idToken == null
            ) {

                throw new RuntimeException(
                    "Invalid Google token"
                );

            }



            // =====================================================
            // GET GOOGLE USER INFORMATION
            // =====================================================

            GoogleIdToken.Payload payload =

                idToken.getPayload();



            // =====================================================
            // GET EMAIL
            // =====================================================

            String email =
                    payload.getEmail();



            // =====================================================
            // CHECK EMAIL
            // =====================================================

            if (
                email == null
                ||
                email.trim().isEmpty()
            ) {

                throw new RuntimeException(
                    "Google account email not found"
                );

            }



            // =====================================================
            // CHECK EMAIL VERIFIED
            // =====================================================

            Boolean emailVerified =
                    payload.getEmailVerified();


            if (
                emailVerified == null
                ||
                !emailVerified
            ) {

                throw new RuntimeException(
                    "Google email is not verified"
                );

            }



            // =====================================================
            // GET USER NAME
            // =====================================================

            String name =

                (String)
                payload.get(
                    "name"
                );



            // =====================================================
            // FALLBACK NAME
            // =====================================================

            if (
                name == null
                ||
                name.trim().isEmpty()
            ) {

                name =
                    email.substring(
                        0,
                        email.indexOf("@")
                    );

            }



            // =====================================================
            // CHECK IF USER ALREADY EXISTS
            // =====================================================

            Optional<User> existingUser =

                userRepository
                .findByEmail(
                    email
                );



            // =====================================================
            // EXISTING USER
            // =====================================================

            if (
                existingUser.isPresent()
            ) {

                return existingUser.get();

            }



            // =====================================================
            // CREATE NEW GOOGLE USER
            // =====================================================

            User newUser =
                    new User();



            // =====================================================
            // SET GOOGLE USER NAME
            // =====================================================

            newUser.setName(
                name
            );



            // =====================================================
            // SET GOOGLE EMAIL
            // =====================================================

            newUser.setEmail(
                email
            );



            // =====================================================
            // GENERATE RANDOM PASSWORD
            //
            // Google users do not need to enter
            // your application's password.
            //
            // A random password is stored because
            // your User entity requires a password.
            // =====================================================

            newUser.setPassword(

                UUID
                    .randomUUID()
                    .toString()

            );



            // =====================================================
            // SAVE GOOGLE USER
            // =====================================================

            User savedUser =

                userRepository.save(
                    newUser
                );



            // =====================================================
            // RETURN SAVED USER
            // =====================================================

            return savedUser;


        } catch (
            RuntimeException e
        ) {


            // =====================================================
            // KEEP OUR CUSTOM ERROR MESSAGE
            // =====================================================

            throw e;


        } catch (
            Exception e
        ) {


            // =====================================================
            // GOOGLE AUTHENTICATION ERROR
            // =====================================================

            e.printStackTrace();


            throw new RuntimeException(

                "Google authentication failed: "
                +
                e.getMessage(),

                e

            );

        }

    }



    // =====================================================
    // GET USER BY EMAIL
    // EXISTING CODE - UNCHANGED
    // =====================================================

    public User getUserByEmail(

            String email

    ) {

        return userRepository

                .findByEmail(
                    email
                )

                .orElseThrow(

                    () ->
                    new RuntimeException(
                        "User not found"
                    )

                );

    }



    // =====================================================
    // GET USER BY ID
    // EXISTING CODE - UNCHANGED
    // =====================================================

    public User getUserById(

            Long id

    ) {

        return userRepository

                .findById(
                    id
                )

                .orElseThrow(

                    () ->
                    new RuntimeException(
                        "User not found"
                    )

                );

    }

}