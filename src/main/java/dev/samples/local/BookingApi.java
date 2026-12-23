package dev.samples.local;

import org.springframework.jdbc.core.JdbcTemplate;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;
import static org.springframework.http.HttpStatus.*;

@RestController
@CrossOrigin(origins="http://127.0.0.1:4187")
@RequestMapping("/api")
public class BookingApi {
    private final JdbcTemplate db;

    public BookingApi(JdbcTemplate db) {
        this.db = db;
    }

    record Shop(int id, String name, String district, String service, String address) {}
    record Slot(int hour, String state) {}
    record Card(Shop shop, List<Slot> slots) {}
    record Board(java.time.LocalDate day, List<Card> cards) {}
    record Change(int shop, @NotNull java.time.LocalDate day, int hour,
                  @NotNull @Pattern(regexp="lin|yu") String guest) {}

    private static final List<Shop> SHOPS = List.of(
        new Shop(1,"青石单车铺","河西","维修","榕树街 12 号"),
        new Shop(2,"远山照相馆","河西","摄影","木棉路 17 号"),
        new Shop(3,"南岸快修","南岸","维修","长堤路 6 号"),
        new Shop(4,"光影人像馆","南岸","摄影","滨江里 22 号")
    );
    private static final List<Integer> HOURS = List.of(10,14,16);

    static java.time.LocalDate today() {
        return java.time.LocalDate.now(java.time.ZoneId.of("Asia/Shanghai"));
    }

    @GetMapping("/shops")
    public Board search(@RequestParam(defaultValue="1") int offset,
                        @RequestParam String guest, @RequestParam(defaultValue="") String district,
                        @RequestParam(defaultValue="") String service, @RequestParam(defaultValue="") String q) {
        if (offset<1 || offset>3 || !guest.matches("lin|yu"))
            throw new ResponseStatusException(BAD_REQUEST,"请选择明天起三天内的日期和演示用户");
        var day = today().plusDays(offset);
        var cards = SHOPS.stream()
            .filter(s -> district.isEmpty() || s.district.equals(district))
            .filter(s -> service.isEmpty() || s.service.equals(service))
            .filter(s -> (s.name+s.address).contains(q.strip()))
            .map(s -> {
                var owners = new java.util.HashMap<Integer,String>();
                db.query("SELECT visit_hour,guest FROM bookings WHERE shop=? AND visit_day=?",
                    (org.springframework.jdbc.core.RowCallbackHandler)
                        rs -> owners.put(rs.getInt(1),rs.getString(2)),s.id,day);
                var times = HOURS.stream().map(hour -> new Slot(hour,
                    !owners.containsKey(hour) ? "free" : guest.equals(owners.get(hour)) ? "mine" : "taken")).toList();
                return new Card(s,times);
            }).toList();
        return new Board(day,cards);
    }

    private void validate(Change c) {
        var start = today();
        if (!c.day.isAfter(start) || c.day.isAfter(start.plusDays(3)) || !HOURS.contains(c.hour)
                || SHOPS.stream().noneMatch(s -> s.id==c.shop))
            throw new ResponseStatusException(BAD_REQUEST,"服务或日期已失效，请刷新");
    }

    @PostMapping("/bookings")
    @ResponseStatus(CREATED)
    public void book(@RequestBody @Valid Change c) {
        validate(c);
        try {
            db.update("INSERT INTO bookings(shop,visit_day,visit_hour,guest) VALUES(?,?,?,?)",
                c.shop,c.day,c.hour,c.guest);
        } catch (org.springframework.dao.DuplicateKeyException e) {
            throw new ResponseStatusException(CONFLICT,"这个时段已被预约，请刷新");
        }
    }

    @PostMapping("/bookings/cancel")
    public void cancel(@RequestBody @Valid Change c) {
        validate(c);
        int changed = db.update("DELETE FROM bookings WHERE shop=? AND visit_day=? AND visit_hour=? AND guest=?",
            c.shop,c.day,c.hour,c.guest);
        if (changed!=1) throw new ResponseStatusException(CONFLICT,"只能取消自己的预约");
    }
}
