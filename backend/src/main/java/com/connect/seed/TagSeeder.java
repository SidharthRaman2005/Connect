package com.connect.seed;

import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.connect.entity.Tag;
import com.connect.entity.TagCategory;
import com.connect.entity.TagStatus;
import com.connect.repository.TagRepository;

/**
 * Seeds the predefined, approved tag catalog on startup (M2.2).
 *
 * <p>Runs on every boot and is idempotent: a tag is inserted only if no tag of
 * the same category and name already exists. This keeps the catalog available
 * in production without a separate migration step.
 */
@Component
@Order(1) // run before DevDataSeeder so dummy students can reference seeded tags
public class TagSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(TagSeeder.class);

    /**
     * The curated catalog students choose from — a broad mix spanning tech,
     * the arts, sports, and campus life, not just one branch. Edit here to grow
     * it; the seeder only adds names that are missing, so appending is safe.
     */
    private static final Map<TagCategory, List<String>> CATALOG = Map.of(
            TagCategory.SKILL, List.of(
                    // Technical
                    "Java", "Python", "C", "C++", "JavaScript", "TypeScript",
                    "HTML/CSS", "React", "Angular", "Node.js", "Spring Boot",
                    "Flutter", "Android", "Machine Learning", "Data Science",
                    "SQL", "Cloud Computing", "DevOps", "Cybersecurity", "Git",
                    // Creative
                    "UI/UX Design", "Graphic Design", "Video Editing",
                    "Photography", "Photo Editing", "Content Writing",
                    "Public Speaking", "Singing", "Guitar", "Piano", "Dancing",
                    "Painting", "Sketching",
                    // Other
                    "Chess", "Cooking", "Leadership", "Project Management"),
            TagCategory.INTEREST, List.of(
                    // Tech
                    "Web Development", "App Development", "Artificial Intelligence",
                    "Competitive Programming", "Open Source", "Robotics",
                    "Internet of Things", "Blockchain", "Game Development",
                    "Data Analytics", "Product Design", "Research",
                    // Business
                    "Entrepreneurship", "Startups", "Finance & Investing",
                    // Arts & culture
                    "Music", "Dance", "Drama & Theatre", "Photography",
                    "Film & Cinema", "Painting & Art", "Creative Writing",
                    "Reading",
                    // Sports & fitness
                    "Sports", "Cricket", "Football", "Basketball", "Badminton",
                    "Table Tennis", "Fitness & Gym", "Yoga",
                    // Lifestyle
                    "Travel", "Gaming", "Cooking", "Volunteering",
                    "Environment & Sustainability", "Astronomy"),
            TagCategory.CLUB, List.of(
                    // Technical clubs & chapters
                    "ACM Student Chapter", "NextGen Cloud Club",
                    "GeeksforGeeks VIT-AP Student Chapter", "SEDS Aurora",
                    "Uddeshya Club", "Photon Club", "WiOS – Women in Open Source",
                    "Machine Learning Club (MLC)", "Be A Nerd", "Innovators Quest Club",
                    "Null Chapter", "Open Source Community – VIT-AP",
                    "Computer Society of India (CSI)", "VIT-AP IEEE Student Branch",
                    "Institution of Engineers (IEI) Students' Chapter",
                    // Non-technical clubs
                    "Rotaract Club", "SPIC MACAY Heritage Club", "Anchoring Club",
                    "Western Music Club", "Indian Classical Music Club (ICMC)", "Knit",
                    "Beat The Heat Dance Club", "Book Buzz Club", "Otaku Haven Club",
                    "Kalki Personality Development Club", "Photography Club – VIT-AP",
                    "ELA Club", "Think and Thrive", "DIY Club",
                    // Regional associations
                    "Malayalam Association", "Namma Karunadu Kannada Association",
                    "Bengali Association: Bongojo", "Chaitra Telugu Association",
                    "Semmozhi Tamil Mandram", "Haryana Association",
                    // Previously catalogued clubs
                     "Google Developer Groups","Microsoft Student Chapter",
                    "IEEE"));

    private final TagRepository tagRepository;

    public TagSeeder(TagRepository tagRepository) {
        this.tagRepository = tagRepository;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        int inserted = 0;
        for (var entry : CATALOG.entrySet()) {
            TagCategory category = entry.getKey();
            for (String name : entry.getValue()) {
                if (!tagRepository.existsByCategoryAndNameIgnoreCase(category, name)) {
                    tagRepository.save(new Tag(category, name, TagStatus.APPROVED));
                    inserted++;
                }
            }
        }
        if (inserted > 0) {
            log.info("Tag catalog seeded: {} new approved tag(s) inserted.", inserted);
        }
    }
}
