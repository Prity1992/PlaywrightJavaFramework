package tests;

import com.jayway.jsonpath.JsonPath;
import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.RequestOptions;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.HashMap;
import java.util.List;

public class APITest {

    @Test
    public void e2eAPITest() {

        HashMap<Object, Object> loginPayload = new HashMap<>();
        loginPayload.put("email", "prity@gmail.com");
        loginPayload.put("password", "Pass@123");

        Playwright playwright = Playwright.create();
        APIRequestContext apiRequestContext = playwright.request().newContext();
        APIResponse loginApiResponse = apiRequestContext.post("https://api.eventhub.rahulshettyacademy.com/api/auth/login",
                RequestOptions.create().setData(loginPayload));
        Assert.assertTrue(loginApiResponse.ok(), "Login Successful");
        System.out.println(loginApiResponse.text());

        String loginToken = JsonPath.read(loginApiResponse.text(), "$.token");
        System.out.println("Success token : " + loginToken);

        //Create an Event

        HashMap<Object, Object> createEventPayload = new HashMap<>();
        createEventPayload.put("title", "API_Event_Creation_Playwright");
        createEventPayload.put("description", "API_Event_Creation_Playwright");
        createEventPayload.put("category", "Workshop");
        createEventPayload.put("venue", "Bangalore Stadium");
        createEventPayload.put("city", "Bangalore");
        createEventPayload.put("eventDate", "2026-12-26T02:45:00.000Z");
        createEventPayload.put("price", "50");
        createEventPayload.put("totalSeats", "500");

        APIResponse creatEventResponse = apiRequestContext.post("https://api.eventhub.rahulshettyacademy.com/api/events",
                RequestOptions.create().setHeader("Authorization", "Bearer " + loginToken).setData(createEventPayload));
        Assert.assertTrue(creatEventResponse.ok(), "Event created");
        System.out.println(creatEventResponse.text());

        int eventID = JsonPath.read(creatEventResponse.text(), "$.data.id");
        System.out.println(eventID);

        //Get Event

        APIResponse eventList = apiRequestContext.get("https://api.eventhub.rahulshettyacademy.com/api/events",
                RequestOptions.create().setQueryParam("page", "1")
                        .setQueryParam("limit", "12")
                        .setHeader("Authorization", "Bearer " + loginToken));
        Assert.assertTrue(eventList.ok(), "List of Events fetched");
        System.out.println(eventList.text());

        List<Integer> allEventIDs = JsonPath.read(eventList.text(), "$.data[*].id");
        Assert.assertTrue(allEventIDs.contains(eventID), "The event ID created is present.");

        //Delete Event
        APIResponse deleteEventID = apiRequestContext.delete("https://api.eventhub.rahulshettyacademy.com/api/events/" + eventID,
                RequestOptions.create().setHeader("Authorization", "Bearer " + loginToken));

        Assert.assertTrue(deleteEventID.ok(), "Event deleted");

        //Verify if Event has been deleted
        //GET
        APIResponse deletedEvent = apiRequestContext.get("https://api.eventhub.rahulshettyacademy.com/api/events",
                RequestOptions.create().setQueryParam("page", "1")
                        .setQueryParam("limit", "12")
                        .setHeader("Authorization", "Bearer " + loginToken));
        Assert.assertTrue(deletedEvent.ok(), "The event created is not in the list");

        List<Integer> verifyDeletedEvent = JsonPath.read(deletedEvent.text(), "$.data[*].id");
        Assert.assertFalse(verifyDeletedEvent.contains(eventID), "The list doesnt contain the event ID created");
        System.out.println("The created event has been deleted");

    }
}
