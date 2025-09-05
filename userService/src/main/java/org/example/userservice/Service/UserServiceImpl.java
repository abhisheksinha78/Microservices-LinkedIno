
package org.example.userservice.Service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.*;
import jakarta.transaction.Transactional;
import org.example.share_persistence.AuthDetails.JwtService;
import org.example.share_persistence.Entity.UserAuthentication;
import org.example.share_persistence.Exception.FilterfeildErrorException;
import org.example.share_persistence.Repository.UserAuthenticationRepository;
import org.example.share_persistence.Entity.*;
import org.example.share_persistence.Enum.Degree;
import org.example.share_persistence.Enum.JobApplicationStatus;
import org.example.share_persistence.Exception.UserNotFoundException;
import org.example.share_persistence.MapBuilder.MapBuilder;
import org.example.share_persistence.Repository.*;
import org.example.share_persistence.RequestBean.*;
import org.example.share_persistence.ResponseBean.*;
import org.example.userservice.Assambler.UserModelAssembler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.hateoas.EntityModel;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;

    private final SkillRepository skillRepository;

    private final GroupRepository groupRepository;

    private final PostRepository postRepository;

    private final LikeRepository likeRepository;

    private final CommentRepository commentRepository;

    private final EducationRepository educationRepository;

    private final MessageRepository messageRepository;

    private final NotificationRepository notificationRepository;

    private final UserModelAssembler userModelAssembler;

    private final connectionRepository connectionRepository;

    private final JobApplicationRepository jobApplicationRepository;

    private final ExperienceRepository experienceRepository;

    private final EntityManager entityManager;

    private final JwtService jwtService;
    private final UserAuthenticationRepository userAuthenticationRepository;

    public UserServiceImpl(SkillRepository skillRepository, GroupRepository groupRepository, PostRepository postRepository, LikeRepository likeRepository, CommentRepository commentRepository,EntityManager entityManager, EducationRepository educationRepository, MessageRepository messageRepository, NotificationRepository notificationRepository, UserModelAssembler userModelAssembler, connectionRepository connectionRepository, JobApplicationRepository jobApplicationRepository, ExperienceRepository experienceRepository, JwtService jwtService, UserAuthenticationRepository userAuthenticationRepository) {
        this.skillRepository = skillRepository;
        this.groupRepository = groupRepository;
        this.postRepository = postRepository;
        this.likeRepository = likeRepository;
        this.commentRepository = commentRepository;
        this.educationRepository = educationRepository;
        this.messageRepository = messageRepository;
        this.notificationRepository = notificationRepository;
        this.userModelAssembler = userModelAssembler;
        this.connectionRepository = connectionRepository;
        this.jobApplicationRepository = jobApplicationRepository;
        this.experienceRepository = experienceRepository;
        this.entityManager = entityManager;
        this.jwtService = jwtService;
        this.userAuthenticationRepository = userAuthenticationRepository;
    }

    // get logged-in user from JWT
    @Override
    public User getLoggedInUser(String token) {
        String jwt = token.replace("Bearer ", "");
        String username = jwtService.extractUsername(jwt);

        UserAuthentication auth = userAuthenticationRepository.findByUsername(username)
                .orElseThrow(() -> new UserNotFoundException("Logged-in user not found"));

        return auth.getUser();
    }




    //    insert the data
    @Override
    @Transactional
    public Map<String, Object> createUser(UserRequestBean dto) {
        // 1. Create base User
        try {
            User user = User.builder()
                    .name(dto.getName())
                    .email(dto.getEmail())
                    .profileHeadline(dto.getProfileHeadline())
                    .bio(dto.getBio())
                    .location(dto.getLocation())
                    .build();

            userRepository.save(user);

            // 2. Skills
            if (dto.getSkills() != null) {
                List<Skill> skills = dto.getSkills().stream()
                        .map(skillDTO -> {
                            Skill skill;
                            if (skillDTO.getId() != null) {
                                skill = skillRepository.findById(skillDTO.getId())
                                        .orElseThrow(() -> new RuntimeException("Skill not found with id: " + skillDTO.getId()));
                            } else {
                                skill = Skill.builder().name(skillDTO.getName()).build();
                                skillRepository.save(skill);
                            }
                            skill.getUsers().add(user);
                            return skill;
                        }).collect(Collectors.toList());

                user.setSkills(skills);
            }

            // 3. Groups
            if (dto.getGroups() != null) {
                List<Group> groups = dto.getGroups().stream()
                        .map(groupDTO -> {
                            Group group;
                            if (groupDTO.getId() != null) {
                                group = groupRepository.findById(groupDTO.getId())
                                        .orElseThrow(() -> new RuntimeException("Group not found with id: " + groupDTO.getId()));
                            } else {
                                group = Group.builder()
                                        .name(groupDTO.getName())
                                        .description(groupDTO.getDescription())
                                        .build();
                                groupRepository.save(group);
                            }
                            group.getMembers().add(user);
                            return group;
                        }).collect(Collectors.toList());

                user.setGroups(groups);
            }

            // 4. Posts
            if (dto.getPosts() != null) {
                List<Post> posts = dto.getPosts().stream().map(postDTO -> {
                    Post post = Post.builder()
                            .content(postDTO.getContent())
                            .postedAt(LocalDateTime.now())
                            .user(user)
                            .build();

                    // Comments
                    if (postDTO.getComments() != null) {
                        List<Comment> comments = postDTO.getComments().stream()
                                .map(c -> Comment.builder()
                                        .text(c.getText())
                                        .post(post)
                                        .user(user)
                                        .build())
                                .collect(Collectors.toList());
                        post.setComments(comments);
                    }

                    // Likes
                    if (postDTO.getLikes() != null) {
                        List<Like> likes = postDTO.getLikes().stream()
                                .map(l -> Like.builder()
                                        .post(post)
                                        .user(user)
                                        .build())
                                .collect(Collectors.toList());
                        post.setLikes(likes);
                    }

                    return post;
                }).collect(Collectors.toList());

                postRepository.saveAll(posts);
                user.setPosts(posts);
            }

            // 5. Sent Messages
            if (dto.getSentMessages() != null) {
                List<Message> sentMessages = dto.getSentMessages().stream()
                        .map(msg -> Message.builder()
                                .content(msg.getContent())
                                .sentAt(LocalDateTime.now())
                                .sender(user)
                                .build())
                        .collect(Collectors.toList());

                messageRepository.saveAll(sentMessages);
                user.setSentMessages(sentMessages);
            }

            // 6. Received Messages
            if (dto.getReceivedMessages() != null) {
                List<Message> receivedMessages = dto.getReceivedMessages().stream()
                        .map(msg -> Message.builder()
                                .content(msg.getContent())
                                .sentAt(LocalDateTime.now())
                                .receiver(user)
                                .build())
                        .collect(Collectors.toList());

                messageRepository.saveAll(receivedMessages);
                user.setReceivedMessages(receivedMessages);
            }

            // 7. Connections
            if (dto.getConnections() != null) {
                List<Connection> connections = dto.getConnections().stream()
                        .map(conn -> Connection.builder()
//                            .connectionType(conn.getConnectionType())
                                .user(user)
                                .build())
                        .collect(Collectors.toList());

                connectionRepository.saveAll(connections);
                user.setConnections(connections);
            }

            // 8. Notifications
            if (dto.getNotifications() != null) {
                List<Notification> notifications = dto.getNotifications().stream()
                        .map(n -> Notification.builder()
                                .message(n.getMessage())
                                .createdAt(LocalDateTime.now())
                                .read(false)
                                .user(user)
                                .build())
                        .collect(Collectors.toList());

                notificationRepository.saveAll(notifications);
                user.setNotifications(notifications);
            }

            // 9. Job Applications
            if (dto.getJobApplications() != null) {
                List<JobApplication> applications = dto.getJobApplications().stream()
                        .map(j -> JobApplication.builder()
//                            .position(j.getPosition())
                                .appliedAt(LocalDateTime.now())
                                .status(JobApplicationStatus.PENDING)
                                .user(user)
                                .build())
                        .collect(Collectors.toList());

                jobApplicationRepository.saveAll(applications);
                user.setJobApplications(applications);
            }

            // 10. Education
            if (dto.getEducationList() != null) {
                List<Education> educationList = dto.getEducationList().stream()
                        .map(e -> Education.builder()
                                .school(e.getSchool())
                                .degree(e.getDegree())
                                .fieldOfStudy(e.getFieldOfStudy())
                                .startDate(e.getStartDate())
                                .endDate(e.getEndDate())
                                .description(e.getDescription())
                                .user(user)
                                .build())
                        .collect(Collectors.toList());

                educationRepository.saveAll(educationList);
                user.setEducationList(educationList);
            }

            // 11. Experience (NEW)
            if (dto.getExperiences() != null) {
                List<Experience> experiences = dto.getExperiences().stream()
                        .map(exp -> Experience.builder()
                                .title(exp.getTitle())
                                .companyName(exp.getCompanyName())
                                .location(exp.getLocation())
                                .years(exp.getYears())
                                .startDate(exp.getStartDate())
                                .endDate(exp.getEndDate())
                                .description(exp.getDescription())
                                .user(user)
                                .build())
                        .collect(Collectors.toList());

                experienceRepository.saveAll(experiences);
                user.setExperiences(experiences);
            }

            return Map.of(
                    "message", dto.getName()+"User created successfully with full profile!",
                    "userId", user.getId()
            );
        }
        catch (Exception e) {
            return MapBuilder.of("error", e.getMessage());
        }
    }



    // insert list of data
    @Override
    @Transactional
    public Map<String, Object> createUsers(List<UserRequestBean> dtos) {
        if (dtos == null || dtos.isEmpty()) {
            throw new IllegalArgumentException("User list cannot be null or empty");
        }

        for (UserRequestBean dto : dtos) {
            createUser(dto);
        }

        return MapBuilder.of( dtos.size()+"" ," users created successfully with full profile data.");
    }



    //    user by id
    @Override
    public EntityModel<UserResponseBean> getUserById(String token) {
        User user = getLoggedInUser(token);
        UserResponseBean response = mapUserToResponseBean(user);

        return userModelAssembler.toModel(response, user.getId());
    }


    @Override
    public PageImpl<EntityModel<UserResponseBean>> filterUsers(
            String name,
            String location,
            String profileHeadline,
            String postKeyword,
            List<Degree> degrees,
            List<String> skillNames,
            List<String> groupNames,
            String experienceTitle,
            String experienceCompany,
            String experienceYears,
            Pageable pageable,
            String token) {

        // ✅ logged-in user must exist
        User loggedInUser = getLoggedInUser(token);

        // (your existing validation code … unchanged)
        InputValidator.validateName(name);
        InputValidator.validateLocation(location);
        InputValidator.validateProfileHeadline(profileHeadline);
        InputValidator.validatePostKeyword(postKeyword);
        InputValidator.validateExperienceTitle(experienceTitle);
        InputValidator.validateExperienceCompany(experienceCompany);
        InputValidator.validateExperienceYears(experienceYears);
        InputValidator.validateDegree(degrees);
        InputValidator.validateSkillNames(skillNames);
        InputValidator.validateGroupNames(groupNames);

        try {
            CriteriaBuilder cb = entityManager.getCriteriaBuilder();
            CriteriaQuery<User> cq = cb.createQuery(User.class);
            Root<User> userRoot = cq.from(User.class);
            cq.select(userRoot).distinct(true);

            List<Predicate> predicates = new ArrayList<>();


            if (name != null && !name.isBlank()) {
                String nameFilter = name.trim().toLowerCase();
                predicates.add(cb.like(cb.lower(userRoot.get("name")), "%" + nameFilter + "%"));
            }

            if (location != null && !location.isBlank()) {
                String locationFilter = location.trim().toLowerCase();
                predicates.add(cb.like(cb.lower(userRoot.get("location")), "%" + locationFilter + "%"));
            }

            if (profileHeadline != null && !profileHeadline.isBlank()) {
                String headlineFilter = profileHeadline.trim().toLowerCase();
                predicates.add(cb.like(cb.lower(userRoot.get("profileHeadline")), "%" + headlineFilter + "%"));
            }

            if (postKeyword != null && !postKeyword.isBlank()) {
                String postKeywordFilter = postKeyword.trim().toLowerCase();
                Join<User, Post> postJoin = userRoot.join("posts", JoinType.LEFT);
                predicates.add(cb.like(cb.lower(postJoin.get("content")), "%" + postKeywordFilter + "%"));
            }

            if (degrees != null && !degrees.isEmpty()) {
                Join<User, Education> educationJoin = userRoot.join("educationList", JoinType.LEFT);
                predicates.add(educationJoin.get("degree").in(degrees));
            }

            if (skillNames != null && !skillNames.isEmpty()) {
                Join<User, Skill> skillJoin = userRoot.join("skills", JoinType.LEFT);
                predicates.add(skillJoin.get("name").in(skillNames));
            }

            if (groupNames != null && !groupNames.isEmpty()) {
                Join<User, Group> groupJoin = userRoot.join("groups", JoinType.LEFT);
                predicates.add(groupJoin.get("name").in(groupNames));
            }

            if (experienceTitle != null && !experienceTitle.isBlank()) {
                String expTitleFilter = experienceTitle.trim().toLowerCase();
                Join<User, Experience> expJoin = userRoot.join("experiences", JoinType.LEFT);
                predicates.add(cb.like(cb.lower(expJoin.get("title")), "%" + expTitleFilter + "%"));
            }

            if (experienceCompany != null && !experienceCompany.isBlank()) {
                String expCompanyFilter = experienceCompany.trim().toLowerCase();
                Join<User, Experience> expJoin = userRoot.join("experiences", JoinType.LEFT);
                predicates.add(cb.like(cb.lower(expJoin.get("companyName")), "%" + expCompanyFilter + "%"));
            }

            if (experienceYears != null && !experienceYears.isBlank()) {
                String expYearsFilter = experienceYears.trim().toLowerCase();
                Join<User, Experience> expJoin = userRoot.join("experiences", JoinType.LEFT); // <-- fixed
                predicates.add(cb.like(cb.lower(expJoin.get("years")), "%" + expYearsFilter + "%"));
            }
            cq.where(cb.and(predicates.toArray(new Predicate[0])));

            TypedQuery<User> query = entityManager.createQuery(cq);
            query.setFirstResult((int) pageable.getOffset());
            query.setMaxResults(pageable.getPageSize());



            List<User> users = query.getResultList();

            if (users.isEmpty()) {
                throw new UserNotFoundException("user not found");
            }

            List<EntityModel<UserResponseBean>> responseBeans = users.stream()
                    .map(this::mapUserToResponseBean)   // map entity -> DTO
                    .map(userDto -> userModelAssembler.toModel(userDto, loggedInUser.getId())) // pass logged-in user id
                    .toList();

            return new PageImpl<>(responseBeans, pageable, responseBeans.size());

        } catch (Exception e) {
            throw new FilterfeildErrorException(e.getMessage());
        }
//        return new PageImpl<>(new ArrayList<>(), pageable,new ArrayList<>().size());

    }

//
//    public UUID getLoggedInUserId(String token) {
//        return getLoggedInUser(token).getId();
//    }




    private UserResponseBean mapUserToResponseBean(User user) {
        return UserResponseBean.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .profileHeadline(user.getProfileHeadline())
                .bio(user.getBio())
                .location(user.getLocation())

                .skills(user.getSkills().stream().map(s ->
                        SkillResponseBean.builder()
                                .id(s.getId())
                                .name(s.getName())
                                .build()
                ).toList())

                .groups(user.getGroups().stream().map(g ->
                        GroupResponseBean.builder()
                                .id(g.getId())
                                .name(g.getName())
                                .description(g.getDescription())
                                .build()
                ).toList())

                .experiences(user.getExperiences().stream().map(exp ->
                        ExperienceResponseBean.builder()
                                .id(exp.getId())
                                .title(exp.getTitle())
                                .companyName(exp.getCompanyName())
                                .location(exp.getLocation())
                                .years(exp.getYears())
                                .startDate(exp.getStartDate())
                                .endDate(exp.getEndDate())
                                .description(exp.getDescription())
                                .build()
                ).toList())

                .educationList(user.getEducationList().stream().map(e ->
                        EducationResponseBean.builder()
                                .id(e.getId())
                                .school(e.getSchool())
                                .degree(e.getDegree())
                                .fieldOfStudy(e.getFieldOfStudy())
                                .startDate(e.getStartDate())
                                .endDate(e.getEndDate())
                                .description(e.getDescription())
                                .build()
                ).toList())

//                .jobApplications(user.getJobApplications().stream().map(j ->
//                        JobApplicationResponseBean.builder()
//                                .id(j.getId())
//                                .position(j.getPosition())
//                                .status(j.getStatus())
//                                .appliedAt(j.getAppliedAt())
//                                .jobId(j.getJob() != null ? j.getJob().getId() : null)
//                                .userName(user.getName())
//                                .build()
//                ).toList())

//                .notifications(user.getNotifications().stream().map(n ->
//                        NotificationResponseBean.builder()
//                                .id(n.getId())
//                                .message(n.getMessage())
//                                .read(n.isRead())
//                                .createdAt(n.getCreatedAt())
//                                .userName(n.getUser() != null ? n.getUser().getName() : null)
//                                .build()
//                ).toList())

//                .connections(user.getConnections().stream().map(conn ->
//                        ConnectionResponseBean.builder()
//                                .id(conn.getId())
//                                .connectionType(conn.getConnectionType())
//                                .connectedUserId(conn.getConnectedUser() != null ? conn.getConnectedUser().getId() : null)
//                                .build()
//                ).toList())

//                .sentMessages(user.getSentMessages().stream().map(msg ->
//                        MessageResponseBean.builder()
//                                .id(msg.getId())
//                                .content(msg.getContent())
//                                .sentAt(msg.getSentAt())
//                                .receiverId(msg.getReceiver() != null ? msg.getReceiver().getId() : null)
//                                .senderId(user.getId())
//                                .build()
//                ).toList())

//                .receivedMessages(user.getReceivedMessages().stream().map(msg ->
//                        MessageResponseBean.builder()
//                                .id(msg.getId())
//                                .content(msg.getContent())
//                                .sentAt(msg.getSentAt())
//                                .senderId(msg.getSender() != null ? msg.getSender().getId() : null)
//                                .receiverId(user.getId())
//                                .build()
//                ).toList())

                .posts(user.getPosts().stream().map(post ->
                        PostResponseBean.builder()
                                .id(post.getId())
                                .content(post.getContent())
                                .postedAt(post.getPostedAt())
                                .comments(post.getComments().stream().map(comment ->
                                        CommentResponseBean.builder()
                                                .id(comment.getId())
                                                .text(comment.getText())
                                                .userId(comment.getUser() != null ? comment.getUser().getId() : null)
                                                .build()
                                ).toList())
                                .likes(post.getLikes().stream().map(like ->
                                        LikeResponseBean.builder()
                                                .id(like.getId())
                                                .userId(like.getUser() != null ? like.getUser().getId() : null)
                                                .build()
                                ).toList())
                                .build()
                ).toList())

                .build();
    }



    @Override
    public Map<String,Object> deleteUser(UUID userId) {
//        User user = getLoggedInUser(token);
        if (!userRepository.findById(userId).isPresent()) {
            throw new UserNotFoundException("User Not Found");
        }

        userRepository.deleteById(userId);
        return MapBuilder.of("message","User with ID " + userId + " has been deleted successfully.");
    }

    @Override
    public Map<String,Object> deleteUserall() {
        userRepository.deleteAll();
        return MapBuilder .of("message","All users have been deleted successfully.");
    }

    //    update fully
    @Transactional
    @Override
    public Map<String,Object> updateOwnProfile(UserRequestBean dto, UUID userId) {
//    // ✅ Extract logged-in user from token
//    User loggedInUser = getLoggedInUser(token);
//
//    // ✅ Update only this user
//    User user = userRepository.findById(loggedInUser.getId())
//            .orElseThrow(() -> new UserNotFoundException("User not found with id: " + loggedInUser.getId()));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId));

        // Clear associations before re-adding (careful: prevents duplication)
        user.getSkills().clear();
        user.getGroups().clear();
        user.getEducationList().clear();
        user.getExperiences().clear();
        user.getPosts().clear();
        user.getSentMessages().clear();
        user.getReceivedMessages().clear();
        user.getConnections().clear();
        user.getNotifications().clear();
        user.getJobApplications().clear();

        // ✅ Update base fields
        user.setName(dto.getName());
        user.setEmail(dto.getEmail());
        user.setBio(dto.getBio());
        user.setProfileHeadline(dto.getProfileHeadline());
        user.setLocation(dto.getLocation());

        // ✅ Rebuild associations (same as your existing logic)
        if (dto.getSkills() != null) {
            for (SkillRequestBean skillDTO : dto.getSkills()) {
                Skill skill;
                if (skillDTO.getId() != null && skillRepository.existsById(skillDTO.getId())) {
                    skill = skillRepository.findById(skillDTO.getId()).get();
                } else {
                    skill = Skill.builder().name(skillDTO.getName()).build();
                    skillRepository.save(skill);
                }
                skill.getUsers().add(user);
                user.getSkills().add(skill);
            }
        }

        if (dto.getGroups() != null) {
            for (GroupRequestBean groupDTO : dto.getGroups()) {
                Group group = Group.builder()
                        .name(groupDTO.getName())
                        .description(groupDTO.getDescription())
                        .build();
                group.getMembers().add(user);
                groupRepository.save(group);
                user.getGroups().add(group);
            }
        }

        if (dto.getEducationList() != null) {
            for (EducationRequestBean e : dto.getEducationList()) {
                Education education = Education.builder()
                        .school(e.getSchool())
                        .degree(e.getDegree())
                        .fieldOfStudy(e.getFieldOfStudy())
                        .startDate(e.getStartDate())
                        .endDate(e.getEndDate())
                        .description(e.getDescription())
                        .user(user)
                        .build();
                educationRepository.save(education);
                user.getEducationList().add(education);
            }
        }

        if (dto.getExperiences() != null) {
            for (ExperienceRequestBean e : dto.getExperiences()) {
                Experience exp = Experience.builder()
                        .title(e.getTitle())
                        .companyName(e.getCompanyName())
                        .years(e.getYears())
                        .startDate(e.getStartDate())
                        .endDate(e.getEndDate())
                        .location(e.getLocation())
                        .currentlyWorking(false)
                        .description(e.getDescription())
                        .user(user) // ✅ associate with user
                        .build();
                experienceRepository.save(exp);
                user.getExperiences().add(exp);
            }
        }

        // Job Applications
        if (dto.getJobApplications() != null) {
            for (JobApplicationRequestBean j : dto.getJobApplications()) {
                JobApplication job = JobApplication.builder()
//                        .position(j.getPosition())
//                        .status(j.getStatus())
//                        .appliedAt(j.getAppliedAt())
                        .user(user)
                        .build();
                jobApplicationRepository.save(job);
                user.getJobApplications().add(job);
            }
        }

        // Notifications
        if (dto.getNotifications() != null) {
            for (NotificationRequestBean n : dto.getNotifications()) {
                Notification noti = Notification.builder()
                        .message(n.getMessage())
                        .read(n.isRead())
                        .createdAt(n.getCreatedAt())
                        .user(user)
                        .build();
                notificationRepository.save(noti);
                user.getNotifications().add(noti);
            }
        }

        // Connections
        if (dto.getConnections() != null) {
            for (ConnectionRequestBean conn : dto.getConnections()) {
                User connectedUser = userRepository.findById(conn.getConnectedUserId()).orElse(null);
                if (connectedUser != null) {
                    Connection connection = Connection.builder()
//                            .connectionType(conn.getConnectionType())
                            .user(user)
                            .connectedUser(connectedUser)
                            .build();
                    connectionRepository.save(connection);
                    user.getConnections().add(connection);
                }
            }
        }

        // Sent Messages
        if (dto.getSentMessages() != null) {
            for (MessageRequestBean msg : dto.getSentMessages()) {
                User receiver = userRepository.findById(msg.getReceiverId()).orElse(null);
                if (receiver != null) {
                    Message message = Message.builder()
                            .content(msg.getContent())
                            .sentAt(msg.getSentAt())
                            .sender(user)
                            .receiver(receiver)
                            .build();
                    messageRepository.save(message);
                    user.getSentMessages().add(message);
                }
            }
        }

        // Received Messages
        if (dto.getReceivedMessages() != null) {
            for (MessageRequestBean msg : dto.getReceivedMessages()) {
                User sender = userRepository.findById(msg.getSenderId()).orElse(null);
                if (sender != null) {
                    Message message = Message.builder()
                            .content(msg.getContent())
                            .sentAt(msg.getSentAt())
                            .receiver(user)
                            .sender(sender)
                            .build();
                    messageRepository.save(message);
                    user.getReceivedMessages().add(message);
                }
            }
        }

        // Posts (with comments and likes)
        if (dto.getPosts() != null) {
            for (PostRequestBean postDTO : dto.getPosts()) {
                Post post = Post.builder()
                        .content(postDTO.getContent())
                        .postedAt(postDTO.getPostedAt())
                        .user(user)
                        .build();

                if (postDTO.getComments() != null) {
                    for (CommentRequestBean commentDTO : postDTO.getComments()) {
                        User commentUser = userRepository.findById(commentDTO.getUserId()).orElse(null);
                        if (commentUser != null) {
                            Comment comment = Comment.builder()
                                    .text(commentDTO.getText())
                                    .user(commentUser)
                                    .post(post)
                                    .build();
                            post.getComments().add(comment);
                        }
                    }
                }

                if (postDTO.getLikes() != null) {
                    for (LikeResquestBean likeDTO : postDTO.getLikes()) {
                        User likeUser = userRepository.findById(likeDTO.getUserId()).orElse(null);
                        if (likeUser != null) {
                            Like like = Like.builder()
                                    .user(likeUser)
                                    .post(post)
                                    .build();
                            post.getLikes().add(like);
                        }
                    }
                }

                postRepository.save(post);
                user.getPosts().add(post);
            }
        }

        userRepository.save(user);
        Map<String,Object> map = new HashMap<>();
        map.put("user",user);
        map.put("messages","update successfully");

        return map;
    }


    @Override
    @Transactional
    public Map<String,Object> partialUpdateUser(UUID userId, Map<String, Object> updates) {
//        User existingUser = getLoggedInUser(token);

        if (!userRepository.findById(userId).isPresent()) {
            throw new UserNotFoundException("User not found");
        }

        User existingUser = userRepository.findById(userId).orElse(null);

        for (Map.Entry<String, Object> entry : updates.entrySet()) {
            String key = entry.getKey();
            Object value = entry.getValue();

            switch (key) {
                case "name":
                    existingUser.setName((String) value);
                    break;
                case "email":
                    existingUser.setEmail((String) value);
                    break;
                case "bio":
                    existingUser.setBio((String) value);
                    break;
                case "profileHeadline":
                    existingUser.setProfileHeadline((String) value);
                    break;
                case "location":
                    existingUser.setLocation((String) value);
                    break;
                default:
                    throw new IllegalArgumentException("Invalid field for update: " + key);
            }
        }

        User updatedUser = userRepository.save(existingUser);
        Map<String,Object> map = new HashMap<>();
        map.put("user",existingUser);
        map.put("messages","update successfully");

        return map;
    }
}


