# Final Write-up
**Project:** Sprout (Dealer's Choice) · *Instructor example*

## My app
I made Sprout for people who have a lot of houseplants and forget which ones they watered (me). You put your plants in rooms, and each one says if it's overdue, due today, or OK. There's a Next Day button so you don't have to wait a week to see something change.

## How I built it
The first big thing was the care history. I wanted the newest one on top, and Claude pointed out that if I did that, the top row on the screen is actually the last thing in the list. So deleting the top row could delete the wrong one. After that I told Claude to always pass along the actual thing I clicked, not the row number. I tested it by deleting the top row and the right one went away.

I also asked what happens if I add a watering from a few days ago. Claude said not to save "last watered" at all and just figure it out from the history. That made sense, but then every new plant said "Due Today" even if I just watered it. So I asked for a box where you can type the last day you watered it.

One time Claude wrote `this(1)` and some one-line way of copying a list. It worked, but we never learned that and I knew I couldn't explain it. I asked it to use a normal loop.

## Connecting it to class
This is mostly classes and objects. A Plant has a Room inside it, and it's not just the room's name, it's the actual Room object. A bunch of plants can share one, so when I rename Kitchen they all change. Before this project I didn't really get why that was different from using a String.

My fields are private. If you ask Garden for the rooms it gives you a copy of the list, so you can't sneak a room in without it checking the rules. I also used the loop where you keep track of the biggest number, to find the last day a plant was watered.

## What I learned
References finally make sense to me. The weird part was that the save file has to use names anyway, because you can't put an object in a text file. Also, Claude is good at catching stuff I didn't think about, but if I can't explain the code I shouldn't keep it.

## What's next
I'd let you edit a care entry. Right now if you type the wrong day you have to delete it and add it again, which is kind of annoying.
