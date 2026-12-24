"""The soundtrack of Elbow Room. Twenty-eight original tunes, and six arrangements of melodies that are in
the public domain: Korobeiniki (Russian folk song, 1861), Grieg's Mountain King (1875), Offenbach's
Can-Can (1858), Mozart's Turkish March (1783), Leontovych's Shchedryk (1916) and, for New Year,
"V lesu rodilas yolochka" (Bekman, 1905) with "Jingle Bells" (Pierpont, 1857)."""
from band import Song


def elbow_room():
    s = Song('elbow_room', 116, 32, swing=.12, seed=3)
    mar, tpt, org, bas, gtr, whi = s.part(0, 12, 120, 58), s.part(1, 56, 90, 80, 50), s.part(2, 16, 78, 40), s.part(3, 32, 104), s.part(4, 27, 74, 90), s.part(5, 78, 66, 50, 60)
    A = 'C:4 Am:4 F:4 G7:4 C:4 Am:4 F:2 G7:2 C:4'
    B = 'F:4 G:4 Em7:4 Am:4 Dm7:4 G7:4 C6:4 G7:4'
    a = ('G4:.5 C5 E5:1 D5:.5 C5 G4:1 | A4:.5 C5 E5:1 D5:.5 C5 A4:1 | A4:.5 C5 F5:1! E5:.5 D5 C5:1 | D5:.5 E5 D5 B4 G4:2 |'
         ' G4:.5 C5 E5:1 D5:.5 C5 G4:1 | A4:.5 C5 E5:1 G5:.5 E5 C5:1 | F5:.5 E5 D5 C5 B4 D5 G5:1 | C5:1 E5:.5 G5 C5:1 -:1')
    b = ('A5:1.5! G5:.5 F5:1 C5 | B5:1.5! A5:.5 G5:1 D5 | G5:.5 E5 B4:1 E5:.5 G5 B5:1 | A5:2 E5:1 C5 |'
         ' F5:.5 A5 D5:1 F5:.5 E5 D5:1 | G5:.5 F5 D5 B4 G4:1 B4 | C5:.5 E5 G5 E5 C6:1 G5 | F5:.5 E5 D5 B4 G4:1 -:1')
    s.mel(mar, 0, a, 96)
    s.mel(mar, 8, a, 98, double=(whi, 12))
    s.mel(tpt, 16, b, 88)
    s.mel(mar, 16, b, 70, up=-12)
    s.mel(mar, 24, a, 100, double=(tpt, 0))
    s.mel(tpt, 7, '-:2 G4:.5 C5 E5:1', 74)
    s.mel(tpt, 15, '-:2 [E5,G5]:.5! [E5,G5] [G5,C6]:1!', 84)
    for k, p in enumerate((A, A, B, A)):
        s.comp(org, k * 8, p, '..x...x...x...x.', 78, 60)
        s.comp(gtr, k * 8, p, '..x..xx...x..xx.', 66, 55, .5)
        s.bass(bas, k * 8, p, 'R:1 5:.5 R8:.5 R:1 3:.5 L:.5', 98)
    s.drums(0, 32, 92, kick='x.....x.x.......', snare='....x.......x..o', hat='x.xxx.xxx.xxx.xx', tamb='....x.......x...')
    s.drums(7, 1, 90, tom1='........xx......', tom2='..........xx....', tom3='............xxx.')
    s.drums(15, 1, 92, snare='........x.xxxxxx', crash='................')
    for b0 in (0, 8, 16, 24):
        s.drums(b0, 1, 92, crash='x...............')
    s.drums(16, 8, 80, cow='x...x...x...x...')
    return s


def table_tornado():
    s = Song('table_tornado', 126, 32, seed=4)
    bas, clv, brs, led, ep, gtr = s.part(0, 36, 116), s.part(1, 7, 92, 40), s.part(2, 61, 98, 74, 50), s.part(3, 81, 52, 60, 50, 30), s.part(4, 4, 62, 90), s.part(5, 28, 96, 96)
    v = 'E2:.75! E2:.25 -:.5 G2 A2 B2:.25 - D3:.5 E2 | E2:.75! E2:.25 -:.5 D3 B2 A2:.25 - G2:.5 A2 |'
    s.mel(bas, 0, (v * 2) * 2, 104, gate=.7)
    s.mel(bas, 8, ('C2:.75! C2:.25 -:.5 G2 C3 G2:.25 - A2:.5 B2 | D2:.75! D2:.25 -:.5 A2 D3 A2:.25 - F#2:.5 D2 | E2:.75! E2:.25 -:.5 G2 A2 B2:.25 - D3:.5 E2 | E2:.75! E2:.25 -:.5 D3 B2 A2:.25 - G2:.5 A2 |'
                   ' C2:.75! C2:.25 -:.5 G2 C3 G2:.25 - A2:.5 B2 | D2:.75! D2:.25 -:.5 A2 D3 A2:.25 - F#2:.5 D2 | B1:.75! B1:.25 -:.5 F#2 B2 A2:.25 - F#2:.5 D#2 | B1:.5! B1 D#2 D#2 F#2 F#2 A2 B2 |'), 104, gate=.7)
    s.mel(bas, 16, (v * 2) * 2, 106, gate=.7)
    s.mel(bas, 24, ('A1:.75! A1:.25 -:.5 E2 A2 G2:.25 - E2:.5 D2 | A1:.75! A1:.25 -:.5 E2 G2 A2:.25 - C3:.5 A2 | ' + v + ' C2:.5! C2 C3 C2 D2 D2 D3 D2 | E2:.5! E2 E3 E2 G2 G2 G3 G2 | A2:.5 A2 A#2 A#2 B2 B2 B1 B1 | B1:.5! - B1 - B1:.25 B1 B1 B1 D#2 F#2 A2 B2'), 106, gate=.7)
    riff = '-:1 [G4,B4,E5]:.5! - -:.5 [G4,B4,D5] -:1 | -:1 [G4,B4,E5]:.5! [A4,C5,F#5] [G4,B4,E5]:.5 -:1.5 |'
    s.mel(brs, 4, riff * 2, 96, gate=.8)
    s.mel(brs, 8, '[E4,G4,C5]:3 -:1 | [F#4,A4,D5]:3 -:1 | [G4,B4,E5]:.5! - [G4,B4,E5] - -:2 | -:4 | [E4,G4,C5]:3 -:1 | [F#4,A4,D5]:3 -:1 | [F#4,A4,B4]:3.5 -:.5 | [D#4,A4,B4]:.5! - [D#4,A4,B4]! - [F#4,B4,D#5]:1! -', 86)
    s.mel(brs, 20, riff * 2, 98, gate=.8)
    lead = ('B4:.5 D5 E5:.75! D5:.25 B4:.5 A4 G4 A4 | B4:1.5 G4:.5 E4:1 - | B4:.5 D5 E5:.75! G5:.25 A5:.5 G5 E5 D5 | E5:3 -:1 |')
    s.mel(led, 4, lead, 88)
    s.mel(led, 8, 'G5:1.5! E5:.5 C5:1 E5 | F#5:1.5! D5:.5 A4:1 D5 | E5:.5 F#5 G5 B5 A5 G5 E5 D5 | E5:2 -:2 | G5:1.5! A5:.5 G5:1 E5 | F#5:1.5! G5:.5 A5:1 D5 | B5:.5 A5 F#5 D#5 B4 D#5 F#5 A5 | B5:2! -:2', 88)
    s.mel(led, 20, lead, 90, double=(ep, 12))
    s.mel(led, 24, 'C6:.5! B5 A5 G5 A5:1 E5 | C6:.5! B5 A5 G5 A5:.5 C6 E6:1 | D6:.5 B5 G5 E5 D5 E5 G5 B5 | E5:2 -:2 | C5:.5 E5 G5 C6 D5 F#5 A5 D6 | E5 G5 B5 E6 G5 B5 D6 G6 | A5:1 A#5 B5:2 | -:4', 90)
    for b0 in (0, 4, 16, 20):
        s.comp(clv, b0, 'Em7:4 Em7:4 Em7:4 Em7:4', 'x..x..x.x..x.xx.', 74, 62, .5)
        s.comp(gtr, b0, 'Em7:4 Em7:4 G:4 A:4', '..xx..xx..xx..xx', 62, 64, .4)
    s.comp(ep, 8, 'C:4 D:4 Em7:4 Em7:4 C:4 D:4 B7:4 B7:4', 'x-----x---x-----', 70, 58)
    s.comp(ep, 24, 'Am7:4 Am7:4 Em7:4 Em7:4 C:2 D:2 Em:2 G:2 A:2 B7:2 B7:4', 'x-----x---x-----', 70, 58)
    s.drums(0, 32, 98, kick='X..x..x...x..x..', snare='....X..g.g..X..g', hat='xoxoxoxoxoxoxoxo', open='..............x.')
    s.drums(4, 28, 86, conga1='...x.......x....', conga3='......xx......x.', tamb='....x.......x...')
    for b0 in (0, 8, 16, 24):
        s.drums(b0, 1, 96, crash='X...............')
    for b0 in (7, 15, 23, 31):
        s.drums(b0, 1, 94, snare='........x.x.xxxx', tom2='.........x.x....')
    return s


def goose_on_the_loose():
    s = Song('goose_on_the_loose', 152, 48, seed=5)
    ban, fid, bas, har, gtr = s.part(0, 105, 100, 40), s.part(1, 110, 112, 78, 50), s.part(2, 32, 98), s.part(3, 22, 90, 90), s.part(4, 25, 76, 54)
    A = 'G:4 G:4 C:4 G:4 G:4 Em:4 A7:4 D7:4 G:4 G:4 C:4 G:4 G:4 D7:4 G:4 G:4'
    B = 'C:4 C:4 G:4 G:4 D7:4 D7:4 G:4 G7:4 C:4 C:4 G:4 Em:4 A7:4 D7:4 G:4 D7:4'
    a = ('G4:.5 A4 B4 D5 E5 D5 B4 A4 | B4:1 D5:.5 B4 A4 G4 E4:1 | C5:.5 B4 C5 E5 G5:1! E5 | D5:.5 B4 A4 B4 G4:2 |'
         ' G4:.5 A4 B4 D5 E5 D5 B4 D5 | G5:1 F#5:.5 G5 E5:1 B4 | C#5:.5 E5 A5 G5 E5 C#5 A4 C#5 | D5:1! D5:.5 E5 F#5:1 D5 |'
         ' G5:.5 F#5 G5 D5 B4 D5 G5 B5 | A5:.5 G5 E5 D5 B4 A4 G4:1 | C5:.5 D5 E5 G5 E5:1 C5 | B4:.5 D5 G5 D5 B4 A4 G4:1 |'
         ' B4:.5 A4 B4 D5 G5:1! B5 | A5:.5 F#5 D5 F#5 A5 C6 B5 A5 | G5:1! B4:.5 D5 G4:1 - | G5:.5! - G5 - G5:1 -')
    b = ('E5:1 G5 C6:1.5! A5:.5 | G5:1 E5 C5 E5 | D5:.5 E5 D5 B4 G4:1 B4 | D5:3 -:1 | F#5:1 A5 D6:1.5! C6:.5 | A5:1 F#5 D5 F#5 | G5:.5 A5 G5 D5 B4:1 D5 | F5:3 -:1 |'
         ' E5:1 G5 C6:1.5! A5:.5 | G5:1 E5 C5 E5 | D5:.5 G5 B5 G5 D5:1 B4 | E5:.5 G5 B5 G5 E5:1 B4 | A4:.5 C#5 E5 G5 A5:1 E5 | D5:.5 F#5 A5 C6 D6:1 C6 | B5:1 G5 D5 B4 | A4:.5 B4 C5 D5 E5 F#5 A5 F#5')
    s.mel(fid, 0, a, 94)
    s.mel(har, 16, b, 90)
    s.mel(fid, 32, a, 98, double=(har, -12))
    for b0, p in ((0, A), (16, B)):
        s.arp(ban, b0, p, (0, 1, 2, 4, 1, 2, 4, 3), .5, 86, 55, .6)
        s.comp(gtr, b0, p, '..x...x...x...x.', 78, 50, .5)
        s.bass(bas, b0, p, 'R:2 5:2', 102)
    s.arp(ban, 32, A, (4, 2, 1, 3, 2, 1, 0, 2), .5, 88, 55, .6)
    s.comp(gtr, 32, A, '..x...x...x..xx.', 80, 50, .5)
    s.bass(bas, 32, A, 'R:1 -:.5 R:.5 5:1 R:1', 104)
    s.drums(0, 48, 84, kick='x.......x.......', rim='....x.......x...', shaker='x.x.x.x.x.x.x.x.')
    s.drums(16, 32, 84, snare='..o.x.o...o.x.oo', wood1='x.....x.....x...')
    for b0 in (15, 31, 47):
        s.drums(b0, 1, 90, snare='x.xxx.xxx.xxxxxx')
    return s


def midnight_arcade():
    s = Song('midnight_arcade', 112, 32, seed=6)
    sq, pad, bas, ar, saw = s.part(0, 80, 68, 64, 60, 30), s.part(1, 89, 90, 64, 70, 50), s.part(2, 38, 112), s.part(3, 90, 66, 90, 60, 40), s.part(4, 81, 50, 44, 60, 40)
    P = 'Am:4 F:4 C:4 G:4 Am:4 F:4 Dm7:4 E7:4'
    Q = 'F:4 G:4 Am:4 C:4 F:4 G:4 E7:4 E7:4'
    a = ('E5:1.5 A5:.5 C6:1 B5:.5 A5 | A5:1 G5:.5 F5 C5:2 | E5:1.5 G5:.5 C6:1 D6:.5 C6 | B5:1 A5:.5 G5 D5:2 |'
         ' E5:1.5 A5:.5 C6:1 B5:.5 A5 | C6:1 A5:.5 F5 A5:2 | D6:1 C6:.5 A5 F5:1 A5 | G#5:1 B5:.5 E5 E5:2')
    b = ('A5:.5 C6 F6:1! E6:.5 D6 C6:1 | B5:.5 D6 G6:1! F6:.5 D6 B5:1 | C6:.5 E6 A6:1! G6:.5 E6 C6:1 | E6:2 D6:1 C6 |'
         ' A5:.5 C6 F6:1! E6:.5 D6 C6:1 | D6:.5 B5 G5 B5 D6:1 G6 | G#6:1.5! F6:.5 E6:1 B5 | G#5:.5 B5 D6 E6 G#6:2')
    s.mel(sq, 8, a, 88)
    s.mel(sq, 16, b, 86, double=(saw, -12))
    s.mel(sq, 24, a, 90, double=(saw, 0))
    for k, p in enumerate((P, P, Q, P)):
        s.comp(pad, k * 8, p, 'x---------------', 66, 55, 1)
        s.arp(ar, k * 8, p, (0, 1, 2, 3, 4, 3, 2, 1), .25, 78, 60, .6)
        s.bass(bas, k * 8, p, 'R:.5 R:.5 R8:.5 R:.5 R:.5 R:.5 R8:.5 5:.5', 98, gate=.6)
    s.drums(0, 32, 98, kick='X...x...X...x.x.', snare='....X.......X...', hat='..x...x...x...x.')
    s.drums(8, 24, 88, open='..x...x...x...x.', clap='....x.......x...', shaker='xoxoxoxoxoxoxoxo')
    s.ch[9] = (24, 114, 64, 40, 0)
    for b0 in (7, 15, 23, 31):
        s.drums(b0, 1, 98, tom1='........x.x.....', tom2='...........xx...', tom3='.............xxx')
    for b0 in (8, 16, 24):
        s.drums(b0, 1, 92, crash='x...............')
    return s


def boss_on_the_table():
    """A video-game boss fight. New tune, no relation to any famous skeleton."""
    s = Song('boss_on_the_table', 172, 48, seed=7)
    gt, gt2, bas, sq, pno, brs, orc = s.part(0, 30, 98, 34), s.part(1, 29, 92, 94), s.part(2, 34, 122), s.part(3, 80, 68, 64, 50, 20), s.part(4, 0, 118, 70), s.part(5, 61, 98, 58, 50), s.part(6, 48, 96, 64, 60)
    gallop = 'E2:.5! E2:.25 E2 G2:.5 E2:.25 E2 B2:.5 A#2 A2 G2 | E2:.5! E2:.25 E2 F#2:.5 G2 F#2:1! D#2 |'
    s.mel(gt, 0, gallop * 4, 100, double=(gt2, 7), gate=.75)
    s.mel(bas, 0, gallop * 4, 104, gate=.8)
    C = 'E5:4 C5:4 D5:4 B5:4 E5:4 C5:4 A5:4 B5:4'
    for b0 in (8, 16, 32):
        s.comp(gt, b0, C, 'X--x--x--x--x-x-', 90, 40, .8)
        s.bass(bas, b0, C, 'R:.5 R:.5 R:.5 R:.5 R8:.5 R:.5 R:.5 5:.5', 104, gate=.8)
        s.comp(orc, b0, 'Em:4 C:4 D:4 B:4 Em:4 C:4 Am:4 B7:4', 'x---------------', 72, 58, 1)
    a = ('B4:.75! E5 G5:.5 F#5 E5 D#5 E5 | G5:.75! E5 C5:.5 E5 G5 C6:1 | A5:.75! F#5 D5:.5 F#5 A5 D6:1 | B5:.5 A5 F#5 D#5 B4:1 D#5 |'
         ' B4:.75! E5 G5:.5 B5 A5 G5 F#5 | E5:.75! G5 C6:.5 E6 D6 C6 G5 | A5:.5 C6 E6 C6 A5 G5 F#5 E5 | D#5:.5! F#5 A5 B5 D#6:1! B5')
    s.mel(sq, 8, a, 92)
    s.mel(sq, 16, a, 94, double=(pno, 12))
    s.mel(pno, 4, ('E5:.25 B4 G4 B4 ' * 4 + '| ' + 'E5:.25 A4 F#4 A4 ' * 4 + '|') * 2, 84)
    # bridge in half time, then the piano runs
    D = 'C:4 D:4 Em:4 G:4 C:4 D:4 B:4 B7:4'
    s.comp(orc, 24, D, 'x-------x-------', 80, 58, 1)
    s.comp(gt, 24, D, 'x---------------', 84, 40, 1)
    s.bass(bas, 24, D, 'R:2 5:1 R8:1', 106)
    s.mel(brs, 24, 'G5:2! E5:1 G5 | A5:2! F#5:1 A5 | B5:3! G5:1 | D6:2 B5 | E6:2! D6:1 C6 | D6:2! A5:1 D6 | D#6:4! | B5:.5! - B5 - B5:.5! D#6 F#6:1!', 94)
    s.arp(pno, 24, D, (0, 1, 2, 3, 4, 5, 4, 3, 2, 3, 4, 5, 6, 5, 4, 3), .25, 82, 55, .8)
    s.mel(sq, 32, a, 96, double=(brs, 0))
    s.mel(gt, 40, gallop * 4, 104, double=(gt2, 12), gate=.75)
    s.mel(bas, 40, gallop * 4, 106, gate=.8)
    s.mel(pno, 40, ('E6:.25 D6 B5 G5 E5 G5 B5 D6 E6 G6 E6 D6 B5 G5 E5 D5 | E6:.25 C6 A5 F#5 A5 C6 E6 F#6 G6 F#6 E6 C6 A5 F#5 A5 B5 |') * 4, 88)
    s.drums(0, 24, 104, kick='X.xxX.x.X.xxX.x.', snare='....X.......X...', hat='x.x.x.x.x.x.x.x.')
    s.drums(24, 8, 104, kick='X.......X.x.....', snare='........X.......', ride='x...x...x...x...', tamb='x.x.x.x.x.x.x.x.')
    s.drums(32, 16, 106, kick='X.xxX.xxX.xxX.xx', snare='....X.......X..x', hat='x.x.x.x.x.x.x.x.')
    for b0 in (0, 8, 16, 24, 32, 40):
        s.drums(b0, 1, 104, crash='X...............')
    for b0 in (7, 15, 23, 31, 39, 47):
        s.drums(b0, 1, 104, snare='x.xxx.xxxxxxxxxx', tom2='.x...x..........')
    s.ch[9] = (16, 106, 64, 35, 0)
    return s


def snow_day():
    s = Song('snow_day', 132, 48, meter=3, seed=8)
    cel, mus, pad, piz, flu, hrp = s.part(0, 8, 104, 74, 70), s.part(1, 10, 92, 44, 70), s.part(2, 48, 78, 64, 80), s.part(3, 45, 104, 60, 50), s.part(4, 73, 84, 86, 70), s.part(5, 46, 74, 40, 70)
    P = 'F:3 Dm:3 Bb:3 C7:3 F:3 Dm:3 Gm7:3 C7:3 F:3 A7:3 Dm:3 F7:3 Bb:3 C7:3 F:3 C7:3'
    Q = 'Bb:3 C:3 Am7:3 Dm:3 Gm7:3 C7:3 F:3 F7:3 Bb:3 C:3 Am7:3 D7:3 Gm7:3 C7:3 F:3 C7:3'
    a = ('C5:1 F5 A5 | A5:2 F5:1 | D5:1 F5 Bb5 | A5:.5 G5 E5:2 | C5:1 F5 A5 | D6:2 A5:1 | Bb5:.5 A5 G5:1 D5 | E5:3 |'
         ' C5:1 F5 A5 | C#6:2! A5:1 | F5:1 A5 D6 | C6:.5 A5 F5:2 | D5:1 G5 Bb5 | A5:.5 G5 E5:1 G5 | F5:3 | -:3')
    b = ('D6:2 Bb5:1 | C6:2 G5:1 | E5:1 G5 C6 | A5:3 | Bb5:1 A5 G5 | D5:1 E5 G5 | F5:1 A5 C6 | Eb6:3 |'
         ' D6:2 Bb5:1 | C6:2 G5:1 | E5:1 A5 C6 | F#5:2 A5:1 | G5:1 Bb5 D6 | C6:.5 Bb5 G5:1 E5 | F5:3 | E5:.5 G5 C6:2')
    s.mel(cel, 0, a, 92)
    s.mel(flu, 16, b, 88)
    s.mel(mus, 16, b, 60, up=12)
    s.mel(cel, 32, a, 94, double=(mus, 12))
    for b0, p in ((0, P), (16, Q), (32, P)):
        s.comp(piz, b0, p, '....x...x...', 78, 55, .5)
        s.bass(piz, b0, p, 'R:1 -:2', 100, 2, .6)
        s.comp(pad, b0, p, 'x-----------', 56, 55, 1)
    s.arp(hrp, 16, Q, (0, 1, 2, 3, 4, 5), .5, 70, 55, .9)
    s.drums(0, 48, 70, sleigh='x...x...x...', tri='x...........')
    s.drums(16, 32, 60, shaker='x.x.x.x.x.x.', rim='....o...o...')
    return s


def lounge_lizard():
    s = Song('lounge_lizard', 138, 32, swing=.16, seed=9)
    vib, pno, bas, sax, gtr = s.part(0, 11, 118, 74, 60), s.part(1, 0, 98, 44), s.part(2, 32, 100), s.part(3, 66, 84, 60, 50), s.part(4, 26, 54, 90)
    A = 'BbM7:4 G7:4 Cm7:4 F7:4 BbM7:4 G7:4 Cm7:2 F7:2 Bb6:4'
    B = 'Bb9:4 Bb9:4 EbM7:4 EbM7:4 C9:4 C9:4 F7:4 F7:4'
    a = ('F5:.5 D5 Bb4 D5 F5:1 G5:.5 F5 | -:.5 D5 B4 D5 F5 D5 B4:1 | Eb5:.5 G5 Bb5 G5 -:.5 Eb5 C5 Eb5 | C5:.5 A4 C5 Eb5 G5:1 F5 |'
         ' F5:.5 D5 Bb4 D5 F5:1 A5:.5 F5 | -:.5 Ab5 F5 D5 B4 D5 G4:1 | Eb5:.5 C5 G4 C5 Eb5 C5 A4 C5 | Bb4:1.5! F5:.5 Bb4:1 -')
    b = ('D5:.5 F5 Ab5 C6 Bb5:1! Ab5:.5 F5 | D5:1.5 F5:.5 Ab5:1 - | G5:.5 Bb5 D6 Bb5 G5:1 F5:.5 D5 | Eb5:3 -:1 |'
         ' E5:.5 G5 Bb5 D6 C6:1! Bb5:.5 G5 | E5:1.5 G5:.5 Bb5:1 - | A5:.5 C6 Eb6 C6 A5 F5 Eb5 C5 | F5:1! -:.5 F5 F#5 G5 G#5 A5')
    s.mel(vib, 0, a, 90)
    s.mel(vib, 8, a, 92, double=(gtr, -12))
    s.mel(sax, 16, b, 92, up=-12)
    s.mel(vib, 24, a, 94, double=(sax, -12))
    for k, p in enumerate((A, A, B, A)):
        s.comp(pno, k * 8, p, ('..x...x.....x...', '......x...x.....')[k % 2] + '...x....x.....x.', 70, 56, .6)
        s.bass(bas, k * 8, p, 'R:1 3:1 5:1 L:1', 100)
    s.ch[9] = (32, 122, 64, 40, 0)
    s.drums(0, 32, 84, ride='x...x.x.x...x.x.', pedal='....x.......x...', kick='o...o...o...o...', rim='............o...')
    s.drums(16, 8, 84, snare='......g......g..')
    s.drums(7, 1, 80, snare='........x.x.x.x.')
    s.drums(23, 1, 84, tom1='........x.x.....', tom3='............x.x.')
    return s


def surf_crab():
    s = Song('surf_crab', 164, 32, seed=10)
    tw, tr, bas, org, rh = s.part(0, 27, 104, 54, 90), s.part(1, 25, 84, 90, 80), s.part(2, 34, 112), s.part(3, 17, 86, 80), s.part(4, 28, 110, 40, 70)
    A = 'Em:4 Em:4 Am:4 Em:4 Em:4 Em:4 B7:4 Em:4'
    B = 'Am:4 Am:4 Em:4 Em:4 F:4 F:4 B7:4 B7:4'
    a = ('E4:.5! F#4 G4 A4 B4:1 G4 | B4:.5 C5 B4 A4 G4:1 E4 | A4:.5! B4 C5 D5 E5:1 C5 | B4:.5 G4 E4 G4 B4:2 |'
         ' E5:.5! D5 B4 G4 E5:1 D5:.5 B4 | G4:.5 A4 B4 D5 E5:1! - | D#5:.5 F#5 D#5 B4 A4 B4 D#5 F#5 | E5:1! B4 E4 -')
    b = ('A4:.25 A4 A4 A4 C5 C5 C5 C5 E5 E5 E5 E5 A5 A5 A5 A5 | G5:.25 G5 G5 G5 E5 E5 E5 E5 C5 C5 C5 C5 A4 A4 A4 A4 | B4:.25 B4 B4 B4 E5 E5 E5 E5 G5 G5 G5 G5 B5 B5 B5 B5 | A5:.25 A5 G5 G5 F#5 F#5 G5 G5 E5:2 |'
         ' F5:.25 F5 F5 F5 A5 A5 A5 A5 C6 C6 C6 C6 A5 A5 A5 A5 | F5:1! C5 A4 F4 | F#5:.25 F#5 F#5 F#5 A5 A5 A5 A5 B5 B5 B5 B5 D#6 D#6 D#6 D#6 | B5:1! A5 F#5 D#5')
    s.mel(tw, 0, a, 98, gate=.8)
    s.mel(tw, 8, a, 100, double=(tr, 12), gate=.8)
    s.mel(tw, 16, b, 92, gate=.8)
    s.mel(tw, 24, a, 102, double=(tr, 12), gate=.8)
    for k, p in enumerate((A, A, B, A)):
        s.comp(rh, k * 8, p, 'x.x.x.x.x.x.x.x.', 74, 48, .45)
        s.bass(bas, k * 8, p, 'R:.5 R:.5 3:.5 5:.5 R8:.5 5:.5 3:.5 5:.5' if k == 2 else 'R:1 R:.5 5:.5 R8:1 5:1', 102)
        s.comp(org, k * 8, p, '....x-......x-..', 66, 60, .8)
    s.drums(0, 16, 98, kick='X.....x.X.......', snare='....X.X.....X...', ride='x.x.x.x.x.x.x.x.')
    s.drums(16, 8, 98, tom3='X.xxx.xxX.xxx.xx', kick='X...X...X...X...', snare='....x.......x...')
    s.drums(24, 8, 98, kick='X.....x.X.......', snare='....X.X.....X...', ride='x.x.x.x.x.x.x.x.')
    for b0 in (0, 8, 16, 24):
        s.drums(b0, 1, 98, crash='X...............')
    for b0 in (7, 15, 23, 31):
        s.drums(b0, 1, 100, snare='xxxxxxxxxxxxxxxx')
    return s


def ghost_elevator():
    s = Song('ghost_elevator', 104, 32, swing=.1, seed=11)
    bsn, piz, cla, cel, xyl, oc, str_ = s.part(0, 70, 104, 50), s.part(1, 45, 100, 70), s.part(2, 71, 76, 76, 60), s.part(3, 8, 92, 90, 70), s.part(4, 13, 112, 34, 50), s.part(5, 79, 72, 60, 90, 40), s.part(6, 44, 48, 64, 80)
    P = 'Cm:4 Cm:4 Fm6:4 G7:4 Cm:4 Ab7:4 Dm7b5:2 G7:2 Cm:4'
    Q = 'Fm:4 Fm:4 Cm:4 Cm:4 Ab:4 Ab:4 G7:4 G7:4'
    walk = 'C3:.5 - Eb3 - G3 - F#3 - | C3:.5 - Eb3 - G3 Eb3 D3 - | F3:.5 - Ab3 - C4 - B3 - | G3:.5 - B3 - D3 - G2 - | C3:.5 - Eb3 - G3 - F#3 - | Ab3:.5 - Gb3 - Eb3 - C3 - | D3:.5 - F3 - G3 - B2 - | C3:.5 - G2 - C3:1 - |'
    s.mel(bsn, 0, walk * 2, 92, gate=.7)
    s.mel(bsn, 16, 'F3:.5 - C3 - Ab3 - C3 - | F3:.5 - C3 - F3 G3 Ab3 - | C3:.5 - G2 - Eb3 - G2 - | C3:.5 - D3 - Eb3 F3 F#3 - | Ab3:.5 - Eb3 - C3 - Eb3 - | Ab2:.5 - C3 - Eb3 - Gb3 - | G3:.5 - D3 - B2 - D3 - | G2:.5! - G2! - G3:1! -', 92, gate=.7)
    s.mel(bsn, 24, walk, 94, gate=.7)
    a = ('-:1 G4:.5 Ab4 G4 Eb4 C4:1 | -:1 G4:.5 Ab4 B4 C5 Eb5:1 | D5:1.5! C5:.5 Ab4:1 F4 | B4:1.5 G4:.5 D4:1 - |'
         ' -:1 G4:.5 Ab4 G4 Eb4 C5:1 | Eb5:1.5! C5:.5 Gb4:1 C5 | F5:.5 D5 Ab4 F4 G4 B4 D5 F5 | Eb5:1 C5:.5 G4 C4:1 -')
    b = ('C5:2 Ab4:1 C5 | F5:3! -:1 | Eb5:2 C5:1 G4 | C5:3 -:1 | C5:2 Eb5:1 Gb5 | F5:2 Eb5:1 C5 | B4:.5 D5 F5 Ab5 G5 F5 D5 B4 | G4:.5! - G4! - G5:1! -')
    s.mel(cla, 8, a, 90)
    s.mel(oc, 16, b, 86, up=12)
    s.mel(cla, 24, a, 92, double=(xyl, 12))
    s.mel(xyl, 0, '-:4 | -:2 G5:.25 Ab5 G5 F#5 G5:.5 - | -:4 | -:2 B5:.25 C6 B5 Bb5 B5:.5 - | -:4 | -:4 | -:4 | -:2 C6:.25 B5 Bb5 A5 Ab5 G5 F#5 F5', 84)
    for k, p in enumerate((P, P, Q, P)):
        s.comp(piz, k * 8, p, '..x...x...x...x.', 72, 58, .4)
    s.comp(cel, 16, Q, 'x...x...x...x...', 62, 72, .6)
    s.comp(str_, 16, Q, 'x---------------', 58, 55, 1)
    s.ch[9] = (40, 112, 64, 50, 0)
    s.drums(0, 32, 78, wood1='x.....x.x.....x.', wood2='....x.......x...', kick='o.......o.......', shaker='..o...o...o...o.')
    s.drums(23, 1, 90, tom2='x...x...x.x.x.x.', vibra='............x...')
    return s


def disco_octopus():
    s = Song('disco_octopus', 122, 32, seed=12)
    bas, st, ep, gtr, brs, cla = s.part(0, 33, 116), s.part(1, 48, 104, 64, 60), s.part(2, 4, 78, 44, 40, 30), s.part(3, 28, 100, 92), s.part(4, 61, 80, 76, 50), s.part(5, 81, 46, 50, 60, 30)
    P = 'F#m7:4 F#m7:4 Bm7:4 E7:4 AM7:4 DM7:4 C#7:4 C#7:4'
    Q = 'DM7:4 E:4 C#m7:4 F#m7:4 Bm7:4 C#m7:4 DM7:4 E7:4'
    hook = ('C#5:.5 F#5 A5:.75! G#5:.25 F#5:.5 E5 C#5 E5 | F#5:2 -:2 | D5:.5 F#5 B5:.75! A5:.25 F#5:.5 D5 B4 D5 | E5:2 G#5:1 B5 |'
            ' C#6:.5! B5 A5 E5 C#5:1 E5 | F#5:.5 A5 C#6 A5 F#5:1 D5 | E#5:.5 G#5 B5 G#5 E#5 C#5 B4 G#4 | C#5:.5! - C#5! - C#5:.5 E#5 G#5 B5')
    b = ('A5:1.5 F#5:.5 D5:1 F#5 | B5:1.5 G#5:.5 E5:1 G#5 | G#5:1.5 E5:.5 C#5:1 E5 | A5:3 -:1 | D6:1.5! C#6:.5 B5:1 A5 | G#5:1.5 A5:.5 G#5:1 E5 | F#5:.5 A5 D6 A5 F#5 A5 D6 F#6 | E6:1! D6 B5 G#5')
    s.mel(st, 8, hook, 90, gate=.95)
    s.mel(st, 16, b, 90, double=(cla, 0))
    s.mel(st, 24, hook, 94, double=(cla, 0))
    s.mel(brs, 1, '-:2.5 [A4,C#5,E5]:.5! - [A4,C#5,E5]:.5', 94)
    s.mel(brs, 3, '-:2.5 [G#4,B4,D5]:.5! - [G#4,B4,E5]:.5', 94)
    s.mel(brs, 7, '[F4,B4,C#5]:.5! - [F4,B4,C#5]! - [G#4,B4,F5]:1.5! -:.5', 94)
    s.mel(brs, 23, '-:2 [G#4,B4,D5]:.5! [G#4,B4,E5]! [B4,D5,G#5]:1!', 96)
    for k, p in enumerate((P, P, Q, P)):
        s.bass(bas, k * 8, p, 'R:.5 R8:.5 R:.5 R8:.5 R:.5 R8:.5 5:.5 R8:.5', 102, gate=.6)
        s.comp(ep, k * 8, p, 'x-----x---x-----', 70, 58, .9)
        s.comp(gtr, k * 8, p, '..x.x.xx..x.x.xx', 72, 64, .35)
    s.drums(0, 32, 102, kick='X...X...X...X...', snare='....x.......x...', clap='....x.......x...', open='..x...x...x...x.', hat='xo.oxo.oxo.oxo.o')
    s.drums(8, 24, 78, tamb='xoxoxoxoxoxoxoxo')
    s.drums(16, 8, 80, conga1='..x.....x..x....', conga2='......x.......x.')
    for b0 in (0, 8, 16, 24):
        s.drums(b0, 1, 96, crash='X...............')
    for b0 in (15, 31):
        s.drums(b0, 1, 98, snare='........xxxxxxxx', tom2='....xx..........')
    return s


def samba_de_moss():
    s = Song('samba_de_moss', 104, 32, seed=13)
    flu, nyl, bas, pno, tbn = s.part(0, 73, 100, 74, 60), s.part(1, 24, 92, 44, 50), s.part(2, 32, 112), s.part(3, 0, 88, 88), s.part(4, 57, 66, 60, 50)
    P = 'DM7:4 B7:4 Em7:4 A7:4 DM7:4 F#m7:2 B7:2 Em7:2 A7:2 D6:4'
    Q = 'GM7:4 Gm6:4 F#m7:4 B7:4 E7:4 E7:4 A7:4 A7:4'
    a = ('-:.5 F#5:.25 A5 C#6:.75! A5:.25 F#5:.5 A5:.25 F#5 E5:.5 D5 | D#5:.75 F#5:.25 A5:.5 F#5 D#5:1 - | -:.5 E5:.25 G5 B5:.75! G5:.25 E5:.5 G5:.25 E5 D5:.5 B4 | C#5:.75 E5:.25 G5:.5 E5 C#5:1 - |'
         ' -:.5 F#5:.25 A5 C#6:.75! D6:.25 C#6:.5 A5 F#5 D5 | E5:.75 C#5:.25 A4:.5 C#5 D#5 F#5 A5:1 | G5:.5 F#5:.25 E5 D5:.5 E5 C#5 A4 B4 C#5 | D5:1.5! A4:.5 D5:1 -')
    b = ('B5:1.5 A5:.25 G5 F#5:.5 G5 A5 B5 | Bb5:1.5 A5:.25 G5 E5:.5 G5 Bb5:1 | A5:1.5 G5:.25 F#5 E5:.5 F#5 A5:1 | D#5:.5 F#5 A5 C6 B5:2 |'
         ' G#5:.5 B5 D6 B5 G#5 E5 D5 E5 | F#5:.5 G#5 B5:1 G#5:2 | G5:.5 E5 C#5 E5 G5 B5 A5 G5 | A5:1! - A5:.5 G5:.25 F#5 E5:1')
    s.mel(flu, 0, a, 90)
    s.mel(flu, 8, a, 92, double=(tbn, -24))
    s.mel(flu, 16, b, 92)
    s.mel(flu, 24, a, 94, double=(tbn, -12))
    for k, p in enumerate((P, P, Q, P)):
        s.comp(nyl, k * 8, p, 'x..x..x..x..x.x.' if k % 2 == 0 else '..x..x.x..x..x..', 78, 55, .7, .01)
        s.comp(pno, k * 8, p, '...x..x....x..x.', 60, 62, .5)
        s.bass(bas, k * 8, p, 'R:1.5 5:.5 5:1.5 L:.5', 100)
    s.drums(0, 32, 82, shaker='xoxoxoxoxoxoxoxo', kick='x..xx..xx..xx..x', rim='..x..x....x.x...', agogo1='x...x.x.........', agogo2='..........x.x.x.')
    s.drums(8, 24, 80, conga1='..x...x...x..xx.', conga3='....x.......x...', tamb='...x..x....x..x.')
    for b0 in (7, 15, 23, 31):
        s.drums(b0, 1, 86, timb='........xx.xx.xx', whistle='................')
    s.drums(15, 1, 80, whistle='............x.x.')
    return s


def dust_and_donuts():
    s = Song('dust_and_donuts', 118, 32, seed=14)
    whi, ac, ele, tpt, bas, tim, cho, ban = s.part(0, 78, 96, 64, 90), s.part(1, 25, 90, 40, 50), s.part(2, 27, 84, 90, 80), s.part(3, 56, 98, 70, 80), s.part(4, 32, 108), s.part(5, 47, 100, 50, 70), s.part(6, 52, 84, 64, 90), s.part(7, 105, 92, 80, 50)
    P = 'Am:4 Am:4 C:4 G:4 Am:4 F:4 G:4 Am:4'
    Q = 'F:4 C:4 G:4 Am:4 F:4 C:4 E7:4 E7:4'
    a = ('E5:.5 A5 E5:1.5! D5:.5 C5 D5 | E5:3 -:1 | G5:.5 C6 G5:1.5! F5:.5 E5 F5 | D5:3 -:1 |'
         ' E5:.5 A5 E5:1.5! D5:.5 C5 A4 | F5:.5 A5 C6:2 A5:1 | B5:.5 A5 G5 D5 B4:1 G4 | A4:3 -:1')
    b = ('A5:2! C6:1 A5 | G5:2 E5:1 C5 | D5:2! G5:1 B5 | A5:3 -:1 | A5:2! C6:1 F6 | E6:2 C6:1 G5 | G#5:2 B5:1 D6 | E6:3! -:1')
    s.mel(whi, 0, a, 88)
    s.mel(ele, 8, a, 94, up=-12)
    s.mel(whi, 8, a, 60)
    s.mel(tpt, 16, b, 94)
    s.mel(whi, 24, a, 92, double=(tpt, -12))
    for k, p in enumerate((P, P, Q, P)):
        s.comp(ac, k * 8, p, 'x..xx.x.x..xx.xx', 80, 48, .6, .012)
        s.bass(bas, k * 8, p, 'R:1.5 R:.5 5:1 R:1', 100)
        s.arp(ban, k * 8, p, (0, 2, 1, 3, 2, 4, 3, 1), .25, 64, 57, .5)
    s.comp(cho, 16, Q, 'x---------------', 74, 55, 1)
    s.mel(tim, 7, 'A2:.5 - A2 - E2:.5 E2 A2:1!', 98)
    s.mel(tim, 15, 'A2:.25 A2 A2 A2 A2 A2 A2 A2 E2:1! E2!', 98)
    s.mel(tim, 23, 'E2:.25 E2 E2 E2 E2 E2 E2 E2 E2 E2 E2 E2 E2:1!', 96)
    s.drums(0, 32, 82, kick='x..x....x..x....', rim='....x.......x.xx', shaker='x.xxx.xxx.xxx.xx')
    s.drums(16, 8, 90, snare='x.xxx.xxx.xxx.xx', clap='....x.......x...')
    s.drums(0, 1, 80, vibra='x...............')
    for b0 in (16, 24):
        s.drums(b0, 1, 94, crash='X...............')
    return s


# ------------------------------------------------------------------ free of copyright, arranged here

def korobeiniki():
    s = Song('korobeiniki', 138, 40, seed=15)
    acc, dul, bas, vln, tpt, cho = s.part(0, 21, 118, 54), s.part(1, 15, 110, 84, 50), s.part(2, 58, 92), s.part(3, 40, 96, 40, 60), s.part(4, 61, 78, 70, 50), s.part(5, 52, 78, 64, 80)
    a = 'E5:1! B4:.5 C5 D5:1 C5:.5 B4 | A4:1! A4:.5 C5 E5:1 D5:.5 C5 | B4:1.5 C5:.5 D5:1 E5 | C5:1 A4 A4:2 |'
    b = 'D5:1.5! F5:.5 A5:1 G5:.5 F5 | E5:1.5! C5:.5 E5:1 D5:.5 C5 | B4:1 B4:.5 C5 D5:1 E5 | C5:1 A4 A4:2 |'
    PA, PB = 'E7:4 Am:4 E7:4 Am:4 ', 'Dm:4 Am:4 E7:4 Am:4 '
    s.mel(acc, 0, a + b, 90)
    s.mel(dul, 8, a + b, 90, double=(vln, 0))
    s.mel(tpt, 16, a + b, 92, double=(acc, 0))
    # own variation: running sixteenths over the same harmony
    s.mel(vln, 24, ('E5:.25 F5 E5 D5 E5 B4 C5 D5 D5 E5 D5 C5 D5 C5 B4 C5 | A4:.25 B4 A4 G#4 A4 C5 E5 C5 A5 E5 F5 E5 D5 E5 C5 D5 | B4:.25 C5 B4 A4 B4 G#4 B4 C5 D5 E5 D5 C5 E5 B4 G#4 E4 | C5:.25 E5 A5 E5 C5 A4 C5 E5 A4:1! A5! |'
                    ' D5:.25 E5 F5 G5 A5 G5 F5 E5 D5 F5 A5 D6 A5 G5 F5 E5 | E5:.25 D5 C5 D5 E5 C5 A4 C5 E5 A5 G5 F5 E5 D5 C5 D5 | B4:.25 G#4 B4 D5 E5 D5 B4 G#4 B4 C5 D5 B4 E5 G#5 B5 G#5 | A5:.5 E5 C5 A4 A4:1! -'), 94)
    s.mel(dul, 24, a + b, 74)
    s.mel(tpt, 32, a + b, 98, double=(vln, 12))
    s.mel(dul, 32, a + b, 92, double=(acc, 0))
    for k in range(5):
        s.comp(acc, k * 8, PA + PB, '..x...x...x...x.', 68, 57, .5)
        s.bass(bas, k * 8, PA + PB, 'R:1 5:1 R:1 5:1', 98, gate=.6)
    s.comp(cho, 16, PA + PB, 'x-------x-------', 78, 55, .95)
    s.comp(cho, 32, PA + PB, 'x-------x-------', 84, 55, .95)
    s.tempo = [(0, 132), (32, 140), (64, 148), (96, 156), (128, 166)]
    s.drums(0, 40, 88, kick='x.......x.......', clap='....x.......x...', tamb='..x...x...x...x.')
    s.drums(8, 32, 88, snare='....x..o....x.oo', hat='x.x.x.x.x.x.x.x.')
    s.drums(24, 16, 92, kick='x...x...x...x...')
    for b0 in (7, 15, 23, 31, 39):
        s.drums(b0, 1, 92, snare='x...x...x.x.xxxx')
    for b0 in (8, 16, 24, 32):
        s.drums(b0, 1, 92, crash='x...............')
    return s


def mountain_king():
    s = Song('mountain_king', 120, 48, seed=16)
    piz, bsn, vln, brs, tim, tub, cla, pic = s.part(0, 45, 116, 50, 60), s.part(1, 70, 92, 76, 60), s.part(2, 48, 96, 44, 60), s.part(3, 61, 92, 80, 60), s.part(4, 47, 104, 64, 60), s.part(5, 58, 100), s.part(6, 71, 88, 90, 60), s.part(7, 72, 72, 56, 60)
    p = 'B2:.5 C#3 D3 E3 F#3 D3 F#3:1! | F3:.5 C#3 F3:1! E3:.5 C3 E3:1! | B2:.5 C#3 D3 E3 F#3 D3 F#3 B3 | A3:.5 F#3 D3 F#3 A3:2! |'
    q = 'F#3:.5 G#3 A#3 B3 C#4 A#3 C#4:1! | D4:.5 A#3 D4:1! C#4:.5 A#3 C#4:1! | F#3:.5 G#3 A#3 B3 C#4 A#3 C#4:1! | D4:.5 A#3 D4:1! C#4:2! |'
    t = p + p + q + q + p + p
    s.mel(piz, 0, t, 92, gate=.6)
    s.mel(bsn, 0, t, 78, gate=.6)
    s.mel(cla, 24, t, 88, up=24, gate=.6)
    s.mel(piz, 24, t, 96, up=12, gate=.6)
    s.mel(bsn, 24, t, 90, gate=.6)
    s.mel(vln, 32, q + q + p + p, 96, up=24, gate=.75, double=(pic, 12))
    s.mel(brs, 40, p + p, 104, up=12, gate=.7)
    B1 = 'Bm:4 C#:2 C:2 Bm:4 D:4 '
    B2 = 'F#:4 F#aug:2 F#:2 F#:4 F#aug:2 F#:2 '
    H = B1 * 2 + B2 * 2 + B1 * 2
    for k in (0, 24):
        s.comp(piz, k, H, '..x...x...x...x.', 60 if k == 0 else 82, 50, .4)
        s.bass(tub, k, H, 'R:1 5:1 R:1 5:1', 70 if k == 0 else 98, gate=.5)
    s.tempo = [(0, 112), (32, 118), (64, 126), (96, 138), (112, 148), (128, 160), (144, 174), (160, 188), (176, 204)]
    s.drums(24, 24, 88, kick='x.......x.......', snare='..o...o...o...oo')
    s.drums(32, 16, 94, snare='....x.......x.xx', tamb='x.x.x.x.x.x.x.x.')
    s.drums(40, 8, 104, kick='x...x...x...x...', snare='..x...x...x...xx', crash='x.......x.......')
    s.mel(tim, 40, ('B2:.5! - F#2 - B2 - F#2 - | ') * 7 + 'B2:.25 B2 B2 B2 B2 B2 B2 B2 B2 B2 B2 B2 B2:1!', 104)
    s.drums(47, 1, 104, snare='xxxxxxxxxxxxxxxx')
    return s


def can_can():
    s = Song('can_can', 160, 48, seed=17)
    vln, pic, tpt, tub, acc, xyl, tbn = s.part(0, 48, 100, 50), s.part(1, 72, 84, 84), s.part(2, 56, 92, 72), s.part(3, 58, 104), s.part(4, 3, 104, 40), s.part(5, 13, 110, 90), s.part(6, 57, 88, 60)
    k1 = 'C5:2! D5:.5 F5 E5 D5 | G5:1! G5! G5:.5 A5 E5 F5 | D5:1! D5! D5:.5 F5 E5 D5 | C5:.5 C6 B5 A5 G5 F5 E5 D5 |'
    k2 = 'C5:2! D5:.5 F5 E5 D5 | G5:1! G5! G5:.5 A5 E5 F5 | D5:1! D5! D5:.5 F5 E5 D5 | C5:.5! G5 D5 E5 C5:1! - |'
    H = 'C:4 C:2 C:2 G7:4 C:2 G7:2 C:4 C:4 G7:4 G7:2 C:2 '
    # own strain between the kicks, in F
    m = ('A5:.5! F5 C5 F5 A5 F5 C6:1 | Bb5:.5! G5 E5 G5 Bb5 G5 C6:1 | A5:.5! C6 F6 C6 A5 F5 D5 F5 | E5:.5 G5 C5 E5 F5:1 - | A5:.5! F5 C5 F5 A5 F5 C6:1 | Bb5:.5! G5 E5 G5 D6 C6 Bb5 G5 | F5:.5 A5 C6 F6 D6 B5 G5 B5 | C6:1! G5! E5! G5! |')
    HM = 'F:4 C7:4 F:4 C7:2 F:2 F:4 C7:4 F:2 G7:2 C:4 '
    s.mel(vln, 0, k1 + k2, 96, gate=.7)
    s.mel(vln, 8, k1 + k2, 100, gate=.7, double=(pic, 12))
    s.mel(xyl, 16, m, 94, gate=.7)
    s.mel(tpt, 24, k1 + k2, 98, gate=.7, double=(vln, 0))
    s.mel(xyl, 32, m, 92, gate=.7, double=(vln, -12))
    s.mel(tpt, 40, k1 + k2, 104, gate=.7, double=(vln, 12))
    s.mel(pic, 40, k1 + k2, 92, up=12, gate=.7)
    s.mel(tbn, 24, 'C4:2 E4 | G4:2 E4 | F4:2 D4 | E4:2 G4 | C4:2 E4 | G4:2 E4 | F4:2 G4 | C4:2 -', 88)
    s.mel(tbn, 40, 'C4:2 E4 | G4:2 E4 | F4:2 D4 | E4:2 G4 | C4:2 E4 | G4:2 E4 | F4:2 G4 | C4:2 -', 94)
    for k, h in enumerate((H, H, HM, H, HM, H)):
        s.comp(acc, k * 8, h, '..x...x...x...x.', 84, 55, .4)
        s.bass(tub, k * 8, h, 'R:1 5:1 R:1 5:1', 100, gate=.5)
    s.tempo = [(0, 152), (64, 158), (128, 166), (160, 176)]
    s.drums(0, 48, 90, kick='x...x...x...x...', snare='..x...x...x...x.')
    s.drums(8, 40, 86, hat='x.x.x.x.x.x.x.x.')
    for b0 in (0, 8, 16, 24, 32, 40):
        s.drums(b0, 1, 98, crash='X...............')
    for b0 in (7, 15, 23, 31, 39, 47):
        s.drums(b0, 1, 94, snare='x.x.x.x.xxxxxxxx')
    s.drums(40, 8, 96, crash='x...............')
    return s


def turkish_march():
    s = Song('turkish_march', 128, 41, meter=2, seed=18)
    pno, bas, clv, sq, tamb = s.part(0, 0, 124, 60, 40), s.part(1, 33, 104), s.part(2, 6, 92, 90), s.part(3, 80, 48, 44, 50), None
    A = ('C5:.5! - D5:.25 C5 B4 C5 | E5:.5! - F5:.25 E5 D#5 E5 | B5:.25 A5 G#5 A5 B5 A5 G#5 A5 | C6:1! A5:.5 C6 | B5:.5! A5 G5 A5 | B5:.5! A5 G5 A5 | B5:.5! A5 G5 F#5 | E5:1! ')
    pick = 'B4:.25 A4 G#4 A4 | '
    B = ('G5:.5 G5 A5:.25 G5 F5 E5 | D5:1! E5:.5 F5 | G5:.5 G5 A5:.25 G5 F5 E5 | D5:1! C5:.5 D5 | E5:.5 E5 F5:.25 E5 D5 C5 | B4:1! C5:.5 D5 | E5:.5 E5 F5:.25 E5 D5 C5 | B4:1! ')
    E = ('C5:.5! - D5:.25 C5 B4 C5 | E5:.5! - F5:.25 E5 D#5 E5 | B5:.25 A5 G#5 A5 B5 A5 G#5 A5 | C6:1! A5:.5 B5 | C6:.5! B5 A5 G#5 | A5:.5! E5 F5 D5 | C5:1! B4:.75 A4:.25 | A4:1! ')
    tune = '-:1 ' + pick + A + pick + A + 'E5:.5 F5 | ' + B + pick + E + '-:1'
    s.mel(pno, 0, tune, 96, gate=.85)
    s.mel(sq, 8, '-:1 ' + pick + A, 84, gate=.8)
    s.mel(sq, 24, '-:1 ' + pick + E, 88, up=12, gate=.8)
    HA = 'Am:2 Am:2 Am:2 Am:2 Em:2 Em:2 B7:2 Em:2 '
    HB = 'C:2 G:2 C:2 G:2 Am:2 E7:2 Am:2 E7:2 '
    HE = 'Am:2 Am:2 Am:2 F:2 Am:2 Dm6:2 E7:2 Am:2 '
    s.comp(clv, 1, HA + HA + HB + HE + HE, '..x...x.', 78, 57, .5)
    s.bass(bas, 1, HA + HA + HB + HE + HE, 'R:1 5:1', 100, gate=.6)
    # the last eight bars are a drum-line reprise of the ending, one octave up
    s.mel(pno, 33, E.rstrip() , 98, up=12, gate=.85)
    s.drums(1, 40, 94, kick='X...x...', snare='..x...xx', hat='x.x.x.x.')
    s.drums(9, 32, 82, tamb='x.xxx.xx', open='......x.')
    for b0 in (1, 9, 17, 25, 33):
        s.drums(b0, 1, 98, crash='X.......')
    for b0 in (0, 8, 16, 24, 32, 40):
        s.drums(b0, 1, 94, snare='x.xxxxxx')
    return s


def shchedryk():
    s = Song('shchedryk', 168, 64, meter=3, seed=19)
    glo, cel, cho, bas, tub, vln, tim, gtr = s.part(0, 9, 88, 74, 70), s.part(1, 8, 96, 50, 70), s.part(2, 52, 92, 64, 80), s.part(3, 33, 104), s.part(4, 14, 90, 60, 80), s.part(5, 48, 92, 50, 70), s.part(6, 47, 98, 64, 60), s.part(7, 30, 54, 90, 40)
    o = 'Bb5:1! A5:.5 Bb5 G5:1 | '
    P = 'Gm:3 Gm/F:3 Eb:3 D7:3 '
    s.mel(cel, 0, o * 64, 88)
    s.mel(glo, 16, o * 48, 76, up=12)
    # own counter-melodies and harmony under the famous four notes
    s.mel(cho, 8, 'G4:3 | F4:3 | Eb4:3 | D4:3 | [G4,Bb4]:3 | [F4,Bb4]:3 | [Eb4,G4]:3 | [D4,F#4]:3 |', 84)
    s.mel(vln, 16, 'D5:2 G5:1 | F5:2 D5:1 | Eb5:2 G5:1 | F#5:2 D5:1 | G5:2 Bb5:1 | A5:2 F5:1 | G5:1 Eb5 C5 | D5:3 |' * 2, 90)
    s.mel(cho, 16, '[G4,Bb4,D5]:3 | [F4,Bb4,D5]:3 | [Eb4,G4,C5]:3 | [D4,F#4,A4]:3 |' * 4, 88)
    s.mel(vln, 32, 'G5:1 A5 Bb5 | D6:2! C6:1 | Bb5:1 C6 Bb5 | A5:2 F#5:1 | G5:1 A5 Bb5 | F6:2! D6:1 | Eb6:1 D6 C6 | D6:3! |' * 2, 96)
    s.mel(cho, 32, '[G4,Bb4,D5]:3 | [F4,Bb4,D5]:3 | [Eb4,G4,C5]:3 | [D4,F#4,A4]:3 |' * 4, 94)
    s.mel(tub, 32, ('G4:3 | F4:3 | Eb4:3 | D4:3 |') * 4, 92)
    s.mel(cho, 48, 'D5:3 | D5:3 | C5:3 | A4:3 | [D5,G5]:3 | [D5,F5]:3 | [C5,Eb5]:3 | [A4,D5]:3 |', 84)
    s.bass(bas, 16, P * 12, 'R:1 5:1 R8:1', 98, gate=.7)
    s.comp(gtr, 32, 'G5:3 F5:3 Eb5:3 D5:3 ' * 4, 'x.xxx.x.x.x.', 84, 43, .6)
    s.mel(tim, 31, 'D2:.25 D2 D2 D2 D2 D2 D2 D2 D2:1!', 98)
    s.mel(tim, 32, ('G2:1! - G2 | F2:1 - F2 | Eb2:1 - Eb2 | D2:.5! D2 D2 D2 D2:1! |') * 4, 98)
    s.drums(16, 16, 80, sleigh='x...x...x...', kick='x...........', rim='....x...x...')
    s.drums(32, 16, 98, kick='X.....x.....', snare='....x...x...', hat='x.x.x.x.x.x.', sleigh='x...x...x...')
    s.drums(48, 16, 72, sleigh='x...x...x...', tri='x...........')
    for b0 in (32, 40):
        s.drums(b0, 1, 96, crash='X...........')
    return s


def new_year():
    s = Song('new_year', 126, 48, seed=20)
    cel, tpt, bas, acc, str_, glo, pno = s.part(0, 8, 104, 70, 60), s.part(1, 56, 86, 60, 60), s.part(2, 32, 108), s.part(3, 21, 104, 44), s.part(4, 48, 78, 64, 60), s.part(5, 9, 78, 86, 70), s.part(6, 0, 104, 50)
    # "V lesu rodilas yolochka": the tune begins on the upbeat, so each line starts half a beat early
    y = ('E5:.5 E5 D5 E5 C5 G4 G4 G4 | E5:.5 E5 F5 D5 G5:1.5! G4:.5 | A4:.5 A4 F5 F5 E5 D5 C5 G4 | E5:.5 E5 D5 E5 C5:1.5! G4:.5 |')
    HY = 'C:4 C:2 G7:2 F:2 G7:2 C:2 C:2 '
    j = ('E5:1 E5 E5:2! | E5:1 E5 E5:2! | E5:1 G5 C5:1.5 D5:.5 | E5:3! -:1 | F5:1 F5 F5:1.5 F5:.5 | F5:1 E5 E5 E5:.5 E5 | E5:1 D5 D5 E5 | D5:2! G5! |'
         ' E5:1 E5 E5:2! | E5:1 E5 E5:2! | E5:1 G5 C5:1.5 D5:.5 | E5:3! -:1 | F5:1 F5 F5:1.5 F5:.5 | F5:1 E5 E5 E5:.5 E5 | G5:1 G5 F5 D5 | C5:3! -:1 |')
    HJ = 'C:4 C:4 C:4 C7:4 F:4 C:4 D7:4 G7:4 C:4 C:4 C:4 C7:4 F:4 C:4 G7:4 C:4 '
    s.mel(cel, 0, y * 2, 92)
    s.mel(tpt, 8, y, 88, double=(cel, 12))
    s.mel(str_, 12, y, 94, double=(tpt, 0))
    s.mel(glo, 12, y, 78, up=12)
    s.mel(tpt, 16, j, 92, double=(glo, 12))
    s.mel(cel, 32, y, 94, double=(glo, 12))
    s.mel(tpt, 36, y, 94, double=(str_, 0))
    s.mel(cel, 36, y, 90, up=12)
    s.mel(str_, 40, y * 2, 98, double=(tpt, 0))
    s.mel(glo, 40, y * 2, 84, up=12)
    seq = [(0, HY), (4, HY), (8, HY), (12, HY), (16, HJ), (32, HY), (36, HY), (40, HY), (44, HY)]
    for b0, h in seq:
        s.comp(acc, b0, h, '..x...x...x...x.', 76, 57, .5)
        s.bass(bas, b0, h, 'R:1 5:1 R:1 5:1', 98, gate=.7)
        s.comp(pno, b0, h, '..x...x...x..xx.', 62, 60, .4)
    s.tempo = [(0, 118), (32, 124), (64, 138), (128, 126), (160, 134)]
    s.drums(0, 48, 80, sleigh='x.x.x.x.x.x.x.x.', kick='x.......x.......', rim='....x.......x...')
    s.drums(8, 40, 86, snare='....x.......x..o', hat='x.x.x.x.x.x.x.x.')
    s.drums(16, 16, 88, clap='....x.......x...', kick='x...x...x...x...')
    for b0 in (8, 16, 24, 32, 40):
        s.drums(b0, 1, 90, crash='x...............')
    for b0 in (7, 15, 31, 39, 47):
        s.drums(b0, 1, 88, snare='x...x...x.x.xxxx')
    return s


def nightfall():
    """Something moves between the trees."""
    s = Song('nightfall', 92, 32, seed=21)
    pia, low, cho, tim, bas, bel = s.part(0, 0, 92, 54, 70), s.part(1, 48, 78, 70, 60), s.part(2, 52, 66, 60, 80), s.part(3, 47, 100, 64, 60), s.part(4, 43, 100), s.part(5, 11, 60, 88, 80)
    A = 'Dm:4 Dm:4 Bb:4 A:4 Dm:4 F:4 Gm:4 A7:4'
    B = 'Bb:4 C:4 Dm:4 Dm:4 Gm:4 Bb:4 A7:4 A7:4'
    a = ('D5:1.5 A4:.5 F4:1 E4 | D4:3 -:1 | D5:1 F5:.5 E5 D5:1 Bb4 | A4:2 C#5:2 | D5:1.5 A4:.5 F4:1 A4 | C5:2 A4:1 F4 | G4:.5 A4 Bb4 D5 G5:1 F5 | E5:3 -:1 |')
    b = ('F5:1.5! E5:.5 D5:1 Bb4 | E5:1.5! D5:.5 C5:1 G4 | F5:.5 E5 D5 A4 F4:2 | -:4 | G5:1.5! F5:.5 D5:1 Bb4 | F5:1.5! D5:.5 Bb4:1 F4 | E5:.5 C#5 A4 C#5 E5 G5 A5:1 | A5:.5 G5 E5 C#5 A4:2 |')
    s.arp(pia, 0, A, (0, 2, 4, 2, 3, 2, 1, 2), .5, 66, 50, .9)
    s.mel(pia, 8, a, 90)
    s.arp(bel, 8, A, (4, 2, 3, 1), 1, 52, 72, .9)
    s.mel(cho, 16, b, 92, up=-12, double=(low, 12))
    s.arp(pia, 16, B, (0, 1, 2, 3, 4, 3, 2, 1), .25, 62, 50, .8)
    s.mel(pia, 24, a, 94, double=(low, 0))
    s.arp(bel, 24, A, (4, 2, 3, 1), .5, 50, 72, .9)
    for b0, p in ((0, A), (8, A), (16, B), (24, A)):
        s.comp(low, b0, p, 'x---------------', 62, 48, 1)
        s.bass(bas, b0, p, 'R:.5 R:.5 -:.5 R:.5 5:.5 -:.5 R:.5 L:.5' if b0 else 'R:4', 92, 2)
    s.comp(cho, 8, A, 'x---------------', 50, 53, 1)
    s.comp(cho, 24, A, 'x---------------', 58, 53, 1)
    s.drums(8, 24, 80, kick='X.....x...X.....', rim='....x.......x..x', shaker='x.o.x.o.x.o.x.o.')
    s.drums(16, 8, 88, tom4='x..x..x...x.x...', snare='............x.xx')
    for b0 in (7, 15, 23, 31):
        s.mel(tim, b0, 'A2:.25 A2 A2 A2 A2 A2 A2 A2 A2:.5 A2 A2:1!', 74)
    for b0 in (8, 16, 24):
        s.drums(b0, 1, 80, crash='x...............')
    return s


def neon_mile():
    """Night drive with the roof down."""
    s = Song('neon_mile', 126, 40, seed=22)
    bas, arp, pad, led, ep, bra = s.part(0, 38, 112), s.part(1, 80, 58, 44, 50, 40), s.part(2, 90, 72, 70, 60, 60), s.part(3, 81, 74, 62, 60, 50), s.part(4, 4, 70, 90, 50, 60), s.part(5, 62, 84, 54, 50)
    A = 'Am:4 F:4 C:4 G:4 Am:4 F:4 Dm:4 E7:4'
    B = 'F:4 G:4 Em:4 Am:4 F:4 G:4 C:4 E7:4'
    a = ('E5:1.5! D5:.5 C5:1 A4 | C5:1.5 D5:.5 C5:1 A4 | G4:1.5! C5:.5 E5:1 G5 | D5:3 B4:1 | E5:1.5! D5:.5 C5:1 E5 | A5:1.5 G5:.5 F5:1 C5 | D5:.5 E5 F5 A5 D6:1! C6 | B5:2 G#5:1 E5 |')
    b = ('A5:1.5! G5:.5 F5:1 C5 | B5:1.5! A5:.5 G5:1 D5 | G5:.5 F#5 G5 B5 E5:2 | C6:1! B5:.5 A5 E5:2 | A5:1.5! C6:.5 F6:1 C6 | D6:1.5! B5:.5 G5:1 B5 | E6:.5 D6 C6 G5 E5 G5 C6:1 | B5:1 G#5 E5 B4 |')
    s.arp(arp, 0, A, (0, 2, 4, 5, 4, 2, 3, 2), .25, 62, 57, .6)
    s.arp(arp, 8, A, (0, 2, 4, 5, 4, 2, 3, 2), .25, 58, 57, .6)
    s.arp(arp, 16, B, (5, 4, 2, 4, 3, 2, 0, 2), .25, 58, 57, .6)
    s.arp(arp, 24, A, (0, 4, 2, 5, 3, 4, 2, 6), .25, 56, 57, .6)
    s.arp(arp, 32, B, (5, 4, 2, 4, 3, 2, 0, 2), .25, 58, 57, .6)
    s.mel(led, 8, a, 90)
    s.mel(led, 16, b, 92)
    s.mel(ep, 24, a, 92, double=(led, 12))
    s.mel(led, 32, b, 96, double=(bra, -12))
    for b0, p in ((0, A), (8, A), (16, B), (24, A), (32, B)):
        s.comp(pad, b0, p, 'x---------------', 66, 53, 1)
        s.bass(bas, b0, p, 'R:.25 R:.25 R8:.25 R:.25 R:.25 R:.25 R8:.25 R:.25', 100, 2, .7)
        if b0 != 24:
            s.comp(bra, b0, p, '......x.....x...', 74, 60, .5) if b0 in (16,) else None
    s.drums(4, 36, 100, kick='X...x...X...x...', snare='....X.......X...', clap='....x.......x...', hat='..x...x...x...x.')
    s.drums(16, 8, 80, hat='xoxoxoxoxoxoxoxo', tamb='....x.......x...')
    s.drums(32, 8, 80, hat='xoxoxoxoxoxoxoxo', tamb='....x.......x...')
    for b0 in (7, 15, 23, 31, 39):
        s.drums(b0, 1, 96, tom1='........xx......', tom2='..........xx....', tom3='............xx..', tom4='..............xx')
    for b0 in (4, 8, 16, 24, 32):
        s.drums(b0, 1, 92, crash='X...............')
    return s


def black_lab():
    """Heavy machinery with a grudge."""
    s = Song('black_lab', 138, 32, seed=23)
    gt1, gt2, bas, led, pad, hit0 = s.part(0, 30, 92, 30, 30), s.part(1, 29, 84, 98, 30), s.part(2, 34, 108), s.part(3, 80, 70, 64, 50, 30), s.part(4, 95, 60, 64, 60), s.part(5, 55, 64, 64, 50)
    r1 = 'E2:.25! E2 E3 E2 E2 E2 F3:.5 E2:.25 E2 E3 E2 D3:.5 Bb2 | E2:.25! E2 E3 E2 E2 E2 F3:.5 G3 F3 E3 B2 |'
    r2 = 'C2:.25! C2 C3 C2 C2 C2 G2:.5 C2:.25 C2 C3 C2 Bb2:.5 G2 | D2:.25! D2 D3 D2 D2 D2 A2:.5 F3 E3 D3 C3 | E2:.25! E2 E3 E2 E2 E2 F3:.5 E2:.25 E2 E3 E2 D3:.5 Bb2 | E2:.5! F2 E2 G2 E2 Bb2 A2 F2 |'
    for b0, riff in ((0, r1 * 4), (8, r1 * 4), (16, r2 * 2), (24, r1 * 4)):
        s.mel(gt1, b0, riff, 100, gate=.55, double=(bas, -12 if b0 != 16 else 0))
        if b0:
            s.mel(gt2, b0, riff, 94, up=12 if b0 == 24 else 0, gate=.55)
    l1 = 'E5:1! F5:.5 E5 D5:1 Bb4 | B4:2 -:1 E5:.5 F5 | G5:1! F5:.5 E5 F5:1 D5 | E5:3 -:1 |'
    s.mel(led, 8, l1 * 2, 86)
    s.mel(led, 16, 'G5:1.5! E5:.5 C5:1 E5 | A5:1.5! F5:.5 D5:1 F5 | B5:.5 A5 G5 F5 E5:1 B4 | E5:.5 F5 G5 Bb5 A5 G5 F5 D#5 | G5:1.5! E5:.5 C5:1 G5 | A5:1.5! F5:.5 D6:1 A5 | B5:.25 E5 B5 E5 Bb5 E5 Bb5 E5 A5 E5 A5 E5 G5 E5 F5 E5 | E5:3! -:1 |', 90)
    s.mel(led, 24, l1 * 2, 90, up=12)
    s.comp(pad, 0, 'Em:8 Em:8 Em:8 Em:8', 'x---------------', 70, 52, 1)
    s.comp(pad, 16, 'C:4 Dm:4 Em:8 C:4 Dm:4 Em:8', 'x---------------', 74, 55, 1)
    s.mel(hit0, 8, ('[E3,B3,E4]:1! -:3 | -:4 |') * 4, 100)
    s.mel(hit0, 24, ('[E3,B3,E4]:1! -:3 | -:2 [F3,C4,F4]:1! -:1 |') * 4, 100)
    s.drums(0, 8, 96, kick='X.X...X.X.X...X.', hat='x...x...x...x...')
    s.drums(8, 24, 104, kick='XxX.xxX.XxX.xxXx', snare='....X.......X...', hat='x.x.x.x.x.x.x.x.')
    s.drums(16, 8, 90, ride='x.x.x.x.x.x.x.x.', cow='..x...x...x...x.')
    for b0 in (7, 15, 23, 31):
        s.drums(b0, 1, 100, snare='x.xxx.xxx.xxxxxx', tom4='x...x...x...x...')
    for b0 in (0, 8, 12, 16, 20, 24, 28):
        s.drums(b0, 1, 96, crash='X...............')
    return s


def star_hunters():
    """Five little ships against the dark."""
    s = Song('star_hunters', 134, 40, seed=24)
    hrn, tpt, stg, bas, cho, tim, syn = s.part(0, 60, 104, 50, 60), s.part(1, 56, 92, 76, 60), s.part(2, 48, 78, 64, 50), s.part(3, 38, 104), s.part(4, 52, 70, 64, 80), s.part(5, 47, 100, 64, 50), s.part(6, 81, 52, 40, 50, 40)
    A = 'Cm:4 Ab:4 Eb:4 Bb:4 Cm:4 Ab:4 Fm:4 G:4'
    B = 'Ab:4 Bb:4 Gm:4 Cm:4 Ab:4 Bb:4 Eb:4 G7:4'
    a = ('C4:1.5! G4:.5 C5:2 | Eb5:1 D5:.5 C5 Ab4:2 | Bb4:1.5! G4:.5 Eb5:2 | D5:1 C5:.5 Bb4 F4:2 | C4:1.5! G4:.5 C5:1 Eb5 | F5:1.5 Eb5:.5 C5:2 | Ab4:.5 C5 F5 Ab5 G5:1 F5 | D5:1 Eb5:.5 D5 B4:1 G4 |')
    b = ('C5:1! Eb5 Ab5:1.5 G5:.5 | F5:1! D5 Bb4:2 | G5:1! D5 Bb4:1 D5 | Eb5:1.5 D5:.5 C5:2 | C5:1! Eb5 Ab5:1.5 Bb5:.5 | C6:1! Bb5 F5 D5 | G5:1.5! Bb5:.5 Eb6:2 | D6:.5 C6 B5 G5 F5 D5 B4 G4 |')
    s.arp(stg, 0, A, (0, 1, 2, 1, 3, 1, 2, 1), .25, 72, 48, .7)
    s.mel(hrn, 8, a, 100)
    s.arp(stg, 8, A, (0, 1, 2, 1, 3, 1, 2, 1), .25, 66, 48, .7)
    s.mel(tpt, 16, b, 96, double=(hrn, -12))
    s.arp(stg, 16, B, (0, 2, 1, 2, 3, 2, 1, 2), .25, 66, 48, .7)
    s.mel(tpt, 24, a, 98, up=12, double=(hrn, -12))
    s.arp(syn, 24, A, (0, 2, 4, 5, 4, 2, 3, 2), .25, 60, 60, .6)
    s.arp(stg, 24, A, (0, 1, 2, 1, 3, 1, 2, 1), .25, 62, 48, .7)
    s.mel(tpt, 32, b, 100, double=(hrn, -12))
    s.arp(syn, 32, B, (5, 4, 2, 4, 3, 2, 0, 2), .25, 60, 60, .6)
    s.arp(stg, 32, B, (0, 2, 1, 2, 3, 2, 1, 2), .25, 62, 48, .7)
    for b0, p in ((0, A), (8, A), (16, B), (24, A), (32, B)):
        s.comp(cho, b0, p, 'x---------------', 60 if b0 < 16 else 74, 55, 1)
        s.bass(bas, b0, p, 'R:.5 R:.25 R:.25 R:.5 R8:.5 R:.5 R:.25 R:.25 5:.5 L:.5', 98, 2, .75)
    s.drums(0, 8, 80, kick='X.......X.....x.', snare='g.ggg.ggg.ggg.gg')
    s.drums(8, 32, 100, kick='X..x..x.X..x..x.', snare='....X..g....X.gg', hat='x.x.x.x.x.x.x.x.')
    for b0 in (7, 15, 23, 31, 39):
        s.drums(b0, 1, 96, snare='x.xxx.xxxxxxxxxx', tom3='x...x...x.x.x.x.')
        s.mel(tim, b0, 'G2:.5 G2 G2 G2 G2:.25 G2 G2 G2 G2 G2 G2 G2', 84)
    for b0 in (0, 8, 12, 16, 24, 28, 32, 36):
        s.drums(b0, 1, 94, crash='X...............')
        s.mel(tim, b0, 'C3:1! -:3', 96)
    return s


def lanterns():
    """Down the stairs with one small light."""
    s = Song('lanterns', 96, 36, seed=31)
    har, cel, hrn, piz, cho, bel, bas, flu = (s.part(0, 46, 84, 50, 70), s.part(1, 42, 96, 74, 60), s.part(2, 69, 92, 64, 70), s.part(3, 45, 86, 84, 50), s.part(4, 52, 52, 64, 80),
                                              s.part(5, 8, 72, 90, 80), s.part(6, 43, 104, 60, 40), s.part(7, 73, 74, 44, 70))
    A = 'Dm:4 Bb:4 Gm:4 A:4 Dm:4 F:4 Gm:2 A:2 Dm:4'
    B = 'F:4 C:4 Gm:4 Dm:4 Bb:4 F:4 Gm:2 Em7b5:2 A7:4'
    a = ('D5:1.5 E5:.5 F5:1 A5 | G5:1.5 F5:.5 D5:2 | Bb4:1 D5 G5:1.5 F5:.5 | E5:3 -:1 | D5:1.5 E5:.5 F5:1 A5 | C6:1.5 A5:.5 F5:2 | G5:1 F5:.5 E5 C#5:1 E5 | D5:3 -:1 |')
    b = ('A5:2 C6:1 A5 | G5:1.5 E5:.5 C5:2 | D5:1 G5 Bb5 A5 | F5:3 -:1 | D5:1 F5 Bb5 D6 | C6:1.5 A5:.5 F5:2 | G5:1 Bb5 E5 G5 | C#5:2 E5:1 A4 |')
    s.arp(har, 0, 'Dm:4 Bb:4 Gm:4 A:4', (0, 2, 4, 5, 4, 3, 2, 1), .5, 70, 50, 1.4)
    for b0, p in ((4, A), (12, B), (20, A), (28, B)):
        s.arp(har, b0, p, (0, 2, 4, 5, 4, 3, 2, 1), .5, 64, 50, 1.4)
        s.comp(cho, b0, p, 'x---------------', 60, 55, 1)
        s.bass(bas, b0, p, 'R:1.5 R:.5 5:1 L:1', 88, 2, .9)
        s.comp(piz, b0, p, '....x.......x.x.' if b0 < 20 else '..x.x.x...x.x.xx', 66, 60, .4)
    s.mel(hrn, 4, a, 90)
    s.mel(cel, 12, b, 94, up=-12, double=(bel, 24))
    s.mel(flu, 20, a, 88, double=(hrn, -12))
    s.mel(hrn, 28, b, 94, double=(cel, -12))
    s.mel(bel, 28, 'A6:.5 C7 F6 A6 C7:1 A6 | G6:.5 E6 C6 E6 G6:2 | G6:.5 Bb6 D7 Bb6 G6:1 D6 | A6:.5 F6 D6 F6 A6:2 |', 66)
    s.drums(0, 36, 74, tri='x...............................', shaker='o...o.x.o...o.x.')
    s.drums(4, 32, 86, kick='x.....o.x.......', tom4='........o.....o.')
    s.drums(20, 16, 84, rim='....x.......x...', tamb='....o.o.....o.oo')
    for b0 in (11, 19, 27, 35):
        s.drums(b0, 1, 88, tom2='........x.x.....', tom3='............x.x.', splash='X...............')
    return s


def mine_cart():
    """Bluegrass, one kilometre under the ground."""
    s = Song('mine_cart', 134, 40, seed=32)
    ban, fid, hrm, gtr, bas, pia = s.part(0, 105, 88, 44, 30), s.part(1, 110, 82, 78, 45), s.part(2, 22, 84, 58, 45), s.part(3, 25, 74, 92, 30), s.part(4, 32, 108), s.part(5, 3, 66, 30, 40)
    V, A = 'G:4 G:4 C:4 D7:4', 'G:4 G:4 C:4 G:4 G:4 Em:4 D:4 G:4'
    B = 'C:4 G:4 D:4 G:4 C:4 G:4 A7:4 D7:4'
    a = ('G4:.5 A4 B4 D5 G5:1! D5 | E5:.5 D5 B4 A4 G4:1 B4 | C5:.5 E5 G5 E5 C5:1 E5 | D5:.5 B4 G4 B4 D5:2 | G5:.5! F#5 G5 A5 B5:1 G5 | E5:.5 F#5 G5 E5 B4:1 E5 | D5:.5 E5 F#5 D5 A4:1 C5 | B4:.5 A4 G4:1 G5:1! -:1 |')
    b = ('E5:1! G5:.5 E5 C5:1 E5 | D5:1 B4:.5 D5 G5:2 | F#5:1! A5:.5 F#5 D5:1 F#5 | G5:1 D5:.5 B4 G4:2 | E5:1! G5:.5 A5 C6:1 A5 | B5:1 G5:.5 D5 B4:2 | C#5:.5 E5 A5 G5 E5:1 C#5 | D5:.5 F#5 A5 C6 D6:1! -:1 |')
    for b0, p in ((0, V), (4, A), (12, B), (20, A), (28, B), (36, V)):
        s.arp(ban, b0, p, (0, 3, 2, 4, 1, 3, 2, 4), .25, 72, 55, .8)
        s.comp(gtr, b0, p, '....x.......x.x.', 70, 52, .5)
        s.bass(bas, b0, p, 'R:1 5:1 R:1 L:1', 100, 2, .7)
    s.mel(fid, 4, a, 88)
    s.mel(hrm, 12, b, 90)
    s.mel(fid, 20, a, 90, double=(hrm, -12))
    s.mel(fid, 28, b, 92, double=(pia, 0))
    s.mel(fid, 36, 'B5:.5 G5 D5 G5 B5:1 D6 | B5:.5 G5 D5 G5 B5:2 | C6:.5 G5 E5 G5 C6:1 E6 | D6:.5 C6 A5 F#5 D5:1! -:1 |', 88)
    s.drums(0, 40, 82, kick='X.......X.......', snare='gxoxgxoxgxoxgxox', cow='....x.......x...')
    s.drums(4, 32, 78, wood1='x..x..x.x..x..x.')
    s.drums(20, 16, 80, tamb='....x.......x...', hat='..x...x...x...x.')
    for b0 in (3, 11, 19, 27, 35, 39):
        s.drums(b0, 1, 92, snare='x.xxx.xxxxxxxxxx', wood2='x.x.x.x.xxxxxxxx')
    for b0 in (4, 12, 20, 28, 36):
        s.drums(b0, 1, 88, crash='X...............')
    return s


def stadium():
    """Ninety minutes in three."""
    s = Song('stadium', 130, 40, seed=33)
    tpt, bra, tbn, tub, org, crw, pic = s.part(0, 56, 92, 56, 45), s.part(1, 61, 84, 76, 45), s.part(2, 57, 88, 40, 40), s.part(3, 58, 108), s.part(4, 16, 54, 90, 40), s.part(5, 126, 34, 64, 80), s.part(6, 72, 70, 84, 50)
    A = 'C:4 F:4 G:4 C:4 Am:4 F:4 G:4 C:4'
    B = 'F:4 G:4 Em:4 Am:4 F:4 G:4 C:2 F:2 G:4'
    a = ('G4:.5 C5 E5:1! D5:.5 C5 E5:1 | F5:1.5! E5:.5 C5:2 | D5:.5 D5 G5:1! F5:.5 E5 D5:1 | E5:2 C5:1 -:1 | C5:.5 E5 A5:1! G5:.5 E5 C5:1 | A4:.5 C5 F5:1 E5:.5 D5 C5:1 | B4:.5 D5 G5:1 F5:.5 D5 B4:1 | C5:1 G4:.5 G4 C5:1! -:1 |')
    b = ('A5:1.5! G5:.5 F5:1 A5 | B5:1.5! A5:.5 G5:1 D5 | G5:1 E5:.5 G5 B5:1 G5 | A5:3! -:1 | F5:.5 G5 A5:1 C6 A5 | G5:.5 A5 B5:1 D6 B5 | C6:1! G5 A5 F5 | G5:.5 G5 G5:1 D6:1! -:1 |')
    s.mel(bra, 0, '[C4,E4,G4]:.5! [C4,E4,G4] -:.5 [C4,E4,G4]:.5 [C4,F4,A4]:1 [C4,E4,G4] | [D4,G4,B4]:.5! [D4,G4,B4] -:.5 [D4,G4,B4]:.5 [D4,F4,B4]:1 -:1 |' * 2, 92, gate=.6)
    for b0, p in ((4, A), (12, B), (20, A), (28, B)):
        s.bass(tub, b0, p, 'R:.5 -:.5 5:.5 R:.5 R:.5 -:.5 5:.5 L:.5', 100, 2, .7)
        s.comp(bra, b0, p, '..x...x...x.x...', 74, 55, .5)
        s.comp(org, b0, p, 'x---------------', 58, 60, .95)
    s.bass(tub, 0, 'C:4 G:4 C:4 G:4', 'R:.5 -:.5 5:.5 R:.5 R:.5 -:.5 5:.5 L:.5', 100, 2, .7)
    s.mel(tpt, 4, a, 90)
    s.mel(tpt, 12, b, 92, double=(tbn, -12))
    s.mel(pic, 20, a, 86, up=12, double=(tbn, -24))
    s.mel(tpt, 20, a, 84)
    s.mel(tpt, 28, b, 96, double=(tbn, -12))
    s.mel(bra, 36, '[C4,E4,G4]:.5! [C4,E4,G4] -:.5 [C4,E4,G4]:.5 [C4,F4,A4]:1 [C4,E4,G4] | [D4,G4,B4]:.5! [D4,G4,B4] -:.5 [D4,G4,B4]:.5 [D4,F4,B4]:1 -:1 |' * 2, 92, gate=.6)
    s.bass(tub, 36, 'C:4 G:4 C:4 G:4', 'R:.5 -:.5 5:.5 R:.5 R:.5 -:.5 5:.5 L:.5', 100, 2, .7)
    s.mel(crw, 0, '[C4,G4]:16 [C4,G4]:16', 60)
    s.mel(crw, 28, '[C4,G4]:16 [C4,G4]:16 [C4,G4]:16', 66)
    s.drums(0, 4, 100, clap='x...x...x.x.x...', kick='X...X...X...X...')
    s.drums(36, 4, 100, clap='x...x...x.x.x...', kick='X...X...X...X...')
    s.drums(4, 32, 90, kick='X..xX..xX..xX..x', snare='..x..x..x..x..x.', shaker='xoxoxoxoxoxoxoxo', agogo1='x...x.....x.x...', agogo2='..x...x.x.....x.')
    s.drums(12, 8, 86, conga2='x..x..x.x..x..xx', open='..x...x...x...x.')
    s.drums(28, 8, 90, clap='....x.......x...', conga2='x..x..x.x..x..xx', open='..x...x...x...x.')
    for b0 in (3, 11, 19, 27, 35, 39):
        s.drums(b0, 1, 96, snare='x.xxx.xxx.xxxxxx', whistle='x.......x.x.....')
    for b0 in (4, 12, 20, 28, 36):
        s.drums(b0, 1, 92, crash='X...............')
    return s


def sky_aces():
    """Goggles down, throttle open."""
    s = Song('sky_aces', 148, 40, seed=34)
    hrn, sts, flu, bra, bas, tim, tpt = s.part(0, 60, 98, 52, 60), s.part(1, 48, 78, 76, 55), s.part(2, 73, 78, 88, 60), s.part(3, 61, 76, 40, 45), s.part(4, 43, 104, 64, 40), s.part(5, 47, 92, 64, 50), s.part(6, 56, 84, 60, 50)
    A = 'Bb:4 Eb:4 F:4 Bb:4 Gm:4 Eb:4 C7:4 F:4'
    B = 'Eb:4 F:4 Dm:4 Gm:4 Eb:4 Cm:4 F:4 F7:4'
    a = ('Bb4:1.5! F4:.5 Bb4:1 D5 | G5:3! F5:1 | Eb5:1.5 D5:.5 C5:1 F5 | D5:3 -:1 | Bb4:1.5! D5:.5 G5:1 Bb5 | G5:2! Eb5 | E5:1.5 G5:.5 Bb5:1 G5 | A5:3 -:1 |')
    b = ('G5:1.5! Bb5:.5 Eb6:1 D6 | C6:2 A5 | F5:1.5 A5:.5 D6:1 C6 | Bb5:3 -:1 | G5:1 Bb5 Eb6:1.5! D6:.5 | C6:1 G5 Eb5 G5 | F5:.5 G5 A5 C6 F6:2! | Eb6:1 C6 A5 F5 |')
    I = 'Bb:4 Bb:4 Eb:4 F:4'
    for b0, p in ((0, I), (4, A), (12, B), (20, A), (28, B), (36, I)):
        s.comp(sts, b0, p, 'x.xxx.xxx.xxx.xx', 68, 55, .5)
        s.bass(bas, b0, p, 'R:1 R:.5 R:.5 5:1 R:1', 96, 2, .8)
        s.bass(tim, b0, p, 'R:1 -:1 5:1 -:.5 R:.5', 84, 2, .8)
    s.mel(hrn, 4, a, 94)
    s.mel(sts, 12, b, 92, double=(hrn, -12))
    s.arp(flu, 12, B, (5, 4, 3, 2, 3, 4), .5, 66, 72, .8)
    s.mel(tpt, 20, a, 92, double=(hrn, 0))
    s.arp(flu, 20, A, (3, 4, 5, 6, 5, 4), .5, 66, 72, .8)
    s.mel(tpt, 28, b, 96, up=-12, double=(sts, 12))
    s.mel(hrn, 28, b, 90, up=-12)
    for b0 in (0, 36):
        s.mel(bra, b0, '[Bb3,D4,F4]:1! [Bb3,D4,F4]:.5 [Bb3,D4,F4] [D4,F4,Bb4]:2 | [Bb3,D4,F4]:1! [Bb3,D4,F4]:.5 [Bb3,D4,F4] [F4,Bb4,D5]:2 | [Eb4,G4,Bb4]:1! [Eb4,G4,Bb4]:.5 [Eb4,G4,Bb4] [G4,Bb4,Eb5]:2 | [F4,A4,C5]:3! -:1 |', 90)
    s.comp(bra, 28, B, 'x.....x.x.......', 76, 55, .7)
    s.drums(0, 40, 82, snare='x..xx.x.x..xx.xx', kick='X.......X.......')
    s.drums(12, 8, 80, ride='x...x.x.x...x.x.')
    s.drums(20, 16, 84, ride='x.x.x.x.x.x.x.x.', tamb='....x.......x...')
    for b0 in (3, 11, 19, 27, 35, 39):
        s.drums(b0, 1, 94, snare='xxxxxxxxxxxxxxxx', tom2='x...x...x.x.....', tom3='............x.xx')
    for b0 in (0, 4, 8, 12, 16, 20, 24, 28, 32, 36):
        s.drums(b0, 1, 94, crash='X...............')
    return s


def last_gate():
    """Behind this wall is everybody we like."""
    s = Song('last_gate', 110, 36, seed=35)
    lut, obo, sts, bra, bas, tai, cho, hrn = (s.part(0, 24, 88, 44, 40), s.part(1, 68, 84, 72, 55), s.part(2, 48, 82, 84, 55), s.part(3, 61, 86, 40, 45), s.part(4, 43, 104, 64, 40),
                                              s.part(5, 116, 100, 64, 45), s.part(6, 52, 60, 64, 70), s.part(7, 60, 92, 56, 60))
    I = 'Dm:4 C:4 Bb:4 A:4'
    A = 'Dm:4 C:4 Dm:4 Am:4 Bb:4 C:4 Dm:4 Dm:4'
    B = 'F:4 C:4 Gm:4 Dm:4 Bb:4 F:4 Gm:4 A:4'
    a = ('D5:1! A4:.5 D5 F5:1 E5 | C5:1.5 E5:.5 G5:2 | F5:1 E5:.5 D5 A5:1 F5 | E5:3 -:1 | D5:1! F5 Bb5 A5 | G5:1.5 E5:.5 C5:2 | D5:1 E5:.5 F5 E5:1 C5 | D5:3! -:1 |')
    b = ('A5:1.5! G5:.5 F5:1 C6 | G5:1.5 F5:.5 E5:2 | Bb5:1.5! A5:.5 G5:1 D5 | F5:3 -:1 | D6:1.5! C6:.5 Bb5:1 F5 | A5:1.5 G5:.5 F5:2 | G5:1 Bb5 D6 Bb5 | A5:2! C#6:1 E6 |')
    for b0, p in ((0, I), (4, A), (12, B), (20, A), (28, B)):
        s.arp(lut, b0, p, (0, 2, 3, 4, 3, 2, 3, 1), .25, 66, 50, .9)
        s.bass(bas, b0, p, 'R:1 R:.5 R:.5 R:1 5:.5 R:.5', 96, 2, .8)
        if b0:
            s.comp(sts, b0, p, 'x---------------' if b0 < 20 else 'x-x-xxx-x-x-xxxx', 64, 55, .95 if b0 < 20 else .6)
    s.mel(obo, 4, a, 88)
    s.mel(hrn, 12, b, 94, up=-12, double=(obo, 12))
    s.mel(bra, 20, a, 92, up=-12, double=(obo, 12))
    s.mel(hrn, 28, b, 98, up=-12, double=(bra, 0))
    s.mel(sts, 28, b, 86)
    s.comp(cho, 12, B, 'x---------------', 66, 57, 1)
    s.comp(cho, 28, B, 'x-------x-------', 74, 57, 1)
    for b0 in range(0, 36, 2):
        s.mel(tai, b0, 'D2:1! D2:.5 D2 D2:1! D2:.5 D2:.25 D2 | D2:1! D2:.5 D2 D2:.5! D2 D2 D2 |', 88)
    s.drums(4, 32, 78, snare='x...x.xxx...x.x.', tamb='....x.......x...')
    s.drums(20, 16, 86, kick='X.....x.X.......', open='....x.......x...')
    for b0 in (3, 11, 19, 27, 35):
        s.drums(b0, 1, 92, snare='x.xxx.xxxxxxxxxx', tom3='x.....x.x.x.x.xx')
    for b0 in (4, 12, 20, 24, 28, 32):
        s.drums(b0, 1, 92, crash='X...............')
    return s


def pixel_duel():
    """Two heroes, one screen, no time to read the manual."""
    s = Song('pixel_duel', 152, 40, seed=41)
    sq, saw, bas, gtr, sts, bel = s.part(0, 80, 84, 60, 35), s.part(1, 81, 66, 74, 40), s.part(2, 37, 108), s.part(3, 29, 62, 40, 30), s.part(4, 50, 58, 84, 55), s.part(5, 98, 56, 90, 60)
    I = 'Am:4 Am:4 F:4 G:4'
    A = 'Am:4 F:4 G:4 Em:4 Am:4 F:4 E7:4 E7:4'
    B = 'F:4 G:4 Am:4 C:4 F:4 G:4 Bb:4 E7:4'
    a = ('E5:.5 C5 A4 E5 -:.5 D5 C5:1 | F5:.75! E5:.25 C5:.5 A4 C5:1 F5 | D5:.5 B4 G4 D5 -:.5 G5 F5:.5 D5 | E5:1.5! B4:.5 G4:1 B4 |'
         ' A5:.5 E5 C5 A5 -:.5 G5 E5:1 | F5:.75! G5:.25 A5:.5 F5 C5:1 A4 | G#4:.5 B4 D5 E5 G#5:1! E5 | D5:.5 B4 G#4 B4 E4:1 -:1 |')
    b = ('C6:1.5! A5:.5 F5:1 A5 | B5:1 G5:.5 B5 D6:1 B5 | C6:.5 B5 A5 E5 A5:1! C6 | G5:3 E5:1 | F5:.5 A5 C6 A5 F5:1 C6 | D6:1! B5 G5 B5 | Bb5:.5 F5 D5 F5 Bb5:1 D6 | B5:.5 G#5 E5 G#5 B5:1! E6 |')
    for b0, p in ((0, I), (4, A), (12, B), (20, A), (28, B), (36, I)):
        s.bass(bas, b0, p, 'R:.5 R:.5 R8:.5 R:.5 5:.5 R:.5 R8:.5 L:.5', 102, 2, .7)
        s.comp(gtr, b0, p, 'x..x..x.x..x..x.', 68, 45, .5)
        s.comp(sts, b0, p, 'x---------------', 54, 60, .95)
    s.arp(bel, 0, I, (0, 1, 2, 3, 4, 3, 2, 1), .25, 60, 60, .6)
    s.arp(bel, 36, I, (0, 1, 2, 3, 4, 3, 2, 1), .25, 62, 60, .6)
    s.mel(sq, 4, a, 92, gate=.85)
    s.mel(sq, 12, b, 92, gate=.9)
    s.mel(sq, 20, a, 94, gate=.85, double=(saw, -12))
    s.arp(bel, 20, A, (5, 4, 3, 4, 2, 3, 1, 2), .25, 52, 67, .6)
    s.mel(saw, 28, b, 96, gate=.9, double=(sq, 0))
    s.drums(0, 40, 98, kick='X..x..X...x..x..', snare='....X.......X..g', hat='x.x.x.x.x.x.x.x.')
    s.drums(12, 8, 84, open='..x...x...x...x.')
    s.drums(28, 8, 88, open='..x...x...x...x.', clap='....x.......x...')
    for b0 in (3, 11, 19, 27, 35, 39):
        s.drums(b0, 1, 96, snare='........x.xxxxxx', tom2='x.x.....x.......', tom3='....x.x.........')
    for b0 in (0, 4, 12, 20, 28, 36):
        s.drums(b0, 1, 94, crash='X...............')
    return s


def paper_carnival():
    """The merry-go-round turns at night, and nobody is steering it."""
    s = Song('paper_carnival', 138, 40, swing=.08, seed=42)
    acc, cla, bas, pno, mus, org = s.part(0, 21, 88, 50, 45), s.part(1, 71, 80, 80, 45), s.part(2, 32, 104), s.part(3, 3, 74, 44, 40), s.part(4, 10, 66, 88, 70), s.part(5, 19, 40, 64, 70)
    A = 'Dm:4 Dm:4 Gm:4 A7:4 Dm:4 Bb:4 Gm:2 A7:2 Dm:4'
    B = 'Gm:4 C7:4 F:4 Bb:4 Gm:4 Dm:4 E7:4 A7:4'
    a = ('D5:.5 F5 A5 F5 D5:1 A4 | C#5:.5 D5 F5 D5 A4:1 F4 | G4:.5 Bb4 D5 G5 F5:1! D5 | E5:.5 C#5 A4 C#5 E5:1 -:1 |'
         ' A5:.5 G#5 A5 F5 D5:1 F5 | Bb5:.5 A5 F5 D5 Bb4:1 D5 | G5:.5 F5 D5 Bb4 A4 C#5 E5 G5 | D5:1! A4 D4 -:1 |')
    b = ('Bb5:1.5! A5:.5 G5:1 D5 | C6:1.5 Bb5:.5 G5:1 E5 | A5:1 F5:.5 A5 C6:1 A5 | D6:2! Bb5:1 F5 | G5:.5 Bb5 A5 G5 D5:1 G5 | F5:.5 A5 G5 F5 D5:1 A4 | G#4:.5 B4 D5 E5 G#5:1 B5 | A5:1! E5 C#5 A4 |')
    for b0, p in ((0, A), (8, B), (16, A), (24, B), (32, A)):
        s.bass(bas, b0, p, 'R:1 5:1 R:1 5:1', 102, 2, .7)
        s.comp(pno, b0, p, '..x...x...x...x.', 78, 55, .4)
    s.mel(cla, 0, a, 90)
    s.mel(acc, 8, b, 88)
    s.mel(acc, 16, a, 92, double=(mus, 12))
    s.mel(cla, 24, b, 92, double=(acc, -12))
    s.mel(acc, 32, a, 94, double=(cla, 0))
    s.comp(org, 24, B, 'x---------------', 56, 48, .95)
    s.arp(mus, 24, B, (0, 2, 4, 3, 1, 3, 4, 2), .5, 62, 67, .8)
    s.drums(0, 40, 86, kick='x.......x.......', rim='....x.......x...', shaker='x.x.x.x.x.x.x.x.')
    s.drums(8, 32, 84, snare='..o...o...o...o.', tamb='....x.......x...')
    for b0 in (7, 15, 23, 31, 39):
        s.drums(b0, 1, 90, snare='x..x..x.x.x.xxxx', wood1='..x..x..........')
    for b0 in (0, 8, 16, 24, 32):
        s.drums(b0, 1, 84, crash='x...............')
    return s


def cable_town():
    """Neon signs, wet asphalt, and a phone that rings in another dimension."""
    s = Song('cable_town', 124, 36, swing=.14, seed=43)
    ld, ep, bas, clv, pad, br = s.part(0, 80, 78, 72, 40), s.part(1, 5, 78, 48, 50), s.part(2, 38, 110), s.part(3, 7, 74, 90, 30), s.part(4, 90, 50, 64, 70), s.part(5, 62, 80, 40, 45)
    A = 'Fm7:4 Db:4 Eb:4 Cm7:4'
    B = 'Db:4 Eb:4 Fm7:4 Ab:4 Db:4 Eb:4 C7:4 C7:4'
    a = ('-:.5 C5 Eb5 F5 -:.5 Ab5 F5 Eb5 | F5:.5! - Db5 F5 Ab5:1 F5 | -:.5 Bb4 Eb5 G5 -:.5 Bb5 G5 F5 | Eb5:1.5! C5:.5 Bb4:1 G4 |'
         ' -:.5 C5 Eb5 F5 -:.5 C6 Ab5 F5 | Db6:.5! - Ab5 F5 Db5:1 F5 | G5:.5 Bb5 G5 Eb5 G5 Eb5 Bb4 G4 | C5:2! -:2 |')
    b = ('Ab5:1.5! F5:.5 Db5:1 F5 | G5:1.5 Eb5:.5 Bb4:1 G5 | Ab5:.5 G5 F5 C5 F5:1 Ab5 | C6:3! -:1 | Db6:1 Ab5:.5 F5 Db5:1 Ab5 | Bb5:1 G5:.5 Eb5 Bb5:1 Db6 | C6:.5 Bb5 G5 E5 C5 E5 G5 Bb5 | C6:1! -:1 E5 G5 |')
    for b0, p in ((0, A), (4, A + ' ' + A), (12, B), (20, A + ' ' + A), (28, B)):
        s.bass(bas, b0, p, 'R:.75 R:.25 -:.5 R8:.5 R:.5 5:.5 -:.5 L:.5', 106, 2, .7)
        s.comp(clv, b0, p, 'x..x..x.x..x.xx.', 66, 60, .4)
        s.comp(pad, b0, p, 'x---------------', 54, 55, .95)
    s.mel(ld, 4, a, 88, gate=.8)
    s.mel(ep, 12, b, 92)
    s.mel(ld, 20, a, 90, gate=.8, double=(ep, 0))
    s.mel(ld, 28, b, 92, double=(ep, -12))
    s.comp(br, 12, B, '......x.......x.', 84, 58, .5)
    s.comp(br, 28, B, 'x.....x...x...x.', 86, 58, .5)
    s.drums(0, 36, 98, kick='X.....x...X..x..', snare='....X..g....X...', hat='x.xxx.xxx.xxx.xx')
    s.drums(12, 24, 84, clap='....x.......x...', open='..............x.')
    for b0 in (3, 11, 19, 27, 35):
        s.drums(b0, 1, 92, snare='........x..x.xxx', cow='x..x..x.........')
    for b0 in (0, 4, 12, 20, 28):
        s.drums(b0, 1, 90, crash='X...............')
    return s


def crown_of_static():
    """The last one behind the curtain. It has been waiting for a challenger."""
    s = Song('crown_of_static', 166, 44, seed=44)
    ld, org, gtr, bas, cho, pno = s.part(0, 81, 78, 70, 35), s.part(1, 19, 62, 50, 60), s.part(2, 30, 66, 40, 30), s.part(3, 34, 108), s.part(4, 52, 58, 64, 70), s.part(5, 0, 84, 84, 40)
    I = 'Em:4 Em:4 C:4 B7:4'
    A = 'Em:4 G:4 A:4 C:4 Em:4 D:4 C:4 B7:4'
    B = 'C:4 D:4 G:4 Em:4 Am:4 Em:4 F#7:4 B7:4'
    a = ('B4:.5 E5 F#5 G5 -:.5 F#5 E5:1 | D5:.5 G5 B5 G5 D5:1! B4 | C#5:.5 E5 A5 E5 C#5:1 A5 | G5:1.5! E5:.5 C5:1 E5 |'
         ' B5:.5 G5 E5 B5 -:.5 A5 G5:1 | F#5:.5 A5 D6 A5 F#5:1! D5 | E5:.5 G5 C6 G5 E5 C5 E5 G5 | F#5:1! D#5 B4 -:1 |')
    b = ('G5:2! E5:1 C5 | A5:2 F#5:1 D5 | B5:1.5! A5:.5 G5:1 D5 | E5:3 -:1 | C6:1.5! B5:.5 A5:1 E5 | B5:1.5 A5:.5 G5:1 E5 | A#5:1 C#6:.5 A#5 F#5:1 A#5 | B5:.5 F#5 D#5 F#5 B5:1! D#6 |')
    for b0, p in ((0, I), (4, A), (12, B), (20, A), (28, B), (36, A)):
        s.bass(bas, b0, p, 'R:.5 R:.5 R:.5 R8:.5 R:.5 R:.5 5:.5 L:.5', 102, 2, .7)
        s.comp(gtr, b0, p, 'x.xxx.xxx.xxx.xx', 66, 43, .5)
        s.comp(org, b0, p, 'x---------------', 58, 55, .95)
    s.arp(pno, 0, I, (0, 2, 3, 4, 3, 2, 4, 5), .25, 72, 55, .7)
    s.mel(ld, 4, a, 92, gate=.85)
    s.arp(pno, 12, B, (0, 2, 4, 5, 4, 2, 3, 1), .25, 70, 55, .7)
    s.mel(ld, 12, b, 90)
    s.mel(pno, 20, a, 96, double=(ld, 0))
    s.mel(ld, 28, b, 94, double=(pno, 12))
    s.comp(cho, 28, B, 'x---------------', 66, 57, 1)
    s.comp(cho, 36, A, 'x-------x-------', 68, 57, 1)
    s.mel(ld, 36, a, 98, gate=.85, double=(pno, 12))
    s.drums(0, 44, 100, kick='X.x..xX.X.x..xX.', snare='....X.......X...', hat='x.x.x.x.x.x.x.x.')
    s.drums(12, 8, 86, ride='x.x.x.x.x.x.x.x.')
    s.drums(28, 16, 88, ride='x.x.x.x.x.x.x.x.')
    for b0 in (3, 11, 19, 27, 35, 43):
        s.drums(b0, 1, 98, snare='x.x.xxxxxxxxxxxx', tom1='....x...........', tom3='............x.x.')
    for b0 in (0, 4, 8, 12, 16, 20, 24, 28, 32, 36, 40):
        s.drums(b0, 1, 94, crash='X...............')
    return s


def firefly_square():
    """A small town after the adventure. Somebody left the lights on for us."""
    s = Song('firefly_square', 92, 28, swing=.06, seed=45)
    mus, gtr, bas, flu, sts, ep = s.part(0, 10, 84, 74, 70), s.part(1, 24, 80, 46, 50), s.part(2, 32, 90), s.part(3, 73, 74, 84, 65), s.part(4, 49, 50, 64, 75), s.part(5, 4, 60, 40, 55)
    I = 'F:4 C:4 Dm:4 Bb:4'
    A = 'F:4 C:4 Dm:4 Bb:4 F:4 Am:4 Gm:2 C7:2 F:4'
    B = 'Bb:4 C:4 Am:4 Dm:4 Gm:4 C7:4 F:4 C7:4'
    a = ('C5:1 F5:.5 G5 A5:1.5 G5:.5 | E5:1 G5:.5 E5 C5:2 | F5:1 A5:.5 F5 D5:1 A4 | Bb4:1 D5:.5 F5 D5:2 | C5:1 F5:.5 A5 C6:1.5 A5:.5 | G5:1 E5:.5 C5 E5:2 | D5:.5 G5 Bb5:1 E5:.5 G5 Bb5:1 | A5:1.5 G5:.5 F5:2 |')
    b = ('D5:1.5 F5:.5 Bb5:1 A5 | G5:1.5 E5:.5 C5:2 | C5:1 E5 A5 G5 | F5:3 -:1 | Bb5:1.5 A5:.5 G5:1 D5 | E5:.5 G5 Bb5:1 G5:2 | A5:1 C6:.5 A5 F5:1 C5 | G5:2 E5 |')
    for b0, p in ((0, I), (4, A), (12, B), (20, A)):
        s.arp(gtr, b0, p, (0, 2, 3, 4, 3, 2, 1, 2), .5, 76, 50, .95)
        s.bass(bas, b0, p, 'R:2 5:1 R:1', 88)
    s.mel(mus, 4, a, 88)
    s.mel(flu, 12, b, 84)
    s.mel(mus, 20, a, 90, double=(flu, 0))
    s.comp(sts, 12, B, 'x---------------', 54, 55, 1)
    s.comp(sts, 20, A, 'x---------------', 52, 55, 1)
    s.comp(ep, 4, A, '....x.......x...', 54, 60, .8)
    s.drums(4, 24, 62, kick='x.........x.....', rim='....x.......x...', shaker='x.x.x.x.x.x.x.x.')
    return s


def coupon_king():
    """Everything must go. The shopkeeper dances better than he counts."""
    s = Song('coupon_king', 112, 36, swing=.16, seed=46)
    org, bas, gtr, sax, vib, tpt = s.part(0, 16, 78, 44, 40), s.part(1, 36, 112), s.part(2, 28, 78, 90, 35), s.part(3, 66, 82, 60, 45), s.part(4, 11, 72, 80, 60), s.part(5, 59, 74, 40, 45)
    A = 'Bb7:4 Bb7:4 Eb7:4 Bb7:4 Gm7:4 C7:4 Cm7:2 F7:2 Bb7:4'
    B = 'Eb:4 Eb:4 Dm7:4 G7:4 Cm7:4 F7:4 Bb7:4 F7:4'
    a = ('F4:.5 Bb4 D5 F5 -:.5 Ab5 G5 F5 | D5:.5! - Bb4 D5 F5:1 -:1 | G5:.5 Bb5 G5 Eb5 -:.5 Db5 Eb5 G5 | F5:1.5! D5:.5 Bb4:2 | Bb4:.5 D5 G5 F5 D5:1 Bb4 | C5:.5 E5 G5 Bb5 A5 G5 E5 C5 | Eb5:.5 G5 Bb5 G5 A5 F5 C5 Eb5 | D5:.5! - D5! - Bb4:1 -:1 |')
    b = ('G5:1.5! Bb5:.5 G5:1 Eb5 | Bb4:.5 Eb5 G5 Bb5 C6:1 Bb5 | A5:1.5! F5:.5 D5:1 A5 | B5:1 G5 F5 D5 | Eb5:.5 G5 Bb5 G5 C6:1 G5 | A5:.5 C6 Eb6 C6 A5:1 F5 | D6:1! Bb5 F5 D5 | C5:.5 Eb5 F5 A5 C6:1! -:1 |')
    for b0, p in ((0, 'Bb7:4 Bb7:4 Eb7:4 F7:4'), (4, A), (12, B), (20, A), (28, B)):
        s.bass(bas, b0, p, 'R:.75 R:.25 R8:.5 -:.5 5:.5 L:.5 R:.5 -:.5', 106, 2, .6)
        s.comp(gtr, b0, p, '..xx..x...xx..x.', 72, 60, .35)
        s.comp(org, b0, p, '......x.......x.', 74, 57, .5)
    s.mel(org, 4, a, 88, gate=.85)
    s.mel(sax, 12, b, 88)
    s.mel(vib, 20, a, 92, double=(org, 0))
    s.mel(sax, 28, b, 90, double=(tpt, 0))
    s.drums(0, 36, 92, kick='X..x....X.x.....', snare='....X..g.g..X..g', hat='xoxoxoxoxoxoxoxo')
    s.drums(12, 8, 80, cow='x...x...x...x...')
    s.drums(20, 16, 80, conga1='...x.......x....', conga3='......xx......x.', tamb='....x.......x...')
    for b0 in (3, 11, 19, 27, 35):
        s.drums(b0, 1, 90, snare='........x.x.xxxx', tom2='x..x............')
    for b0 in (4, 12, 20, 28):
        s.drums(b0, 1, 86, crash='X...............')
    return s


def hero_in_socks():
    """Not tall, not strong, not even awake. Still going."""
    s = Song('hero_in_socks', 146, 40, seed=47)
    sq, tpt, bas, sts, bel, hrn = s.part(0, 80, 78, 56, 40), s.part(1, 56, 84, 78, 50), s.part(2, 33, 104), s.part(3, 48, 70, 64, 55), s.part(4, 9, 58, 92, 55), s.part(5, 60, 78, 44, 60)
    I = 'D:4 A:4 Bm:4 G:4'
    A = 'D:4 A:4 Bm:4 F#m:4 G:4 D:4 Em:2 A:2 D:4'
    B = 'G:4 A:4 F#m:4 Bm:4 Em:4 G:4 A:4 A7:4'
    a = ('A4:.5 D5 F#5:1! E5:.5 D5 F#5:1 | E5:1.5! C#5:.5 A4:1 E5 | D5:.5 F#5 B5:1 A5:.5 F#5 D5:1 | C#5:2! A4:1 C#5 | B4:.5 D5 G5:1! F#5:.5 D5 G5:1 | A5:1.5 F#5:.5 D5:1 F#5 | G5:.5 E5 B4 E5 A5 G5 E5 C#5 | D5:1! A4 D5 -:1 |')
    b = ('B5:1.5! G5:.5 D5:1 G5 | C#6:1.5 A5:.5 E5:1 A5 | A5:1 C#6:.5 A5 F#5:1 C#5 | D5:.5 F#5 B5 F#5 D5:1 B4 | E5:1 G5 B5:1.5! A5:.5 | G5:1 D5 G5 B5 | A5:.5 C#6 E6 C#6 A5:1 E5 | G5:.5 E5 C#5 E5 A5:1! C#6 |')
    for b0, p in ((0, I), (4, A), (12, B), (20, A), (28, B), (36, I)):
        s.bass(bas, b0, p, 'R:.5 R:.5 5:.5 R:.5 R8:.5 R:.5 5:.5 L:.5', 98, 2, .75)
        s.comp(sts, b0, p, 'x.xxx.xxx.xxx.xx', 60, 55, .5)
    for b0 in (0, 36):
        s.mel(hrn, b0, '[D4,F#4,A4]:1! [D4,F#4]:.5 [D4,F#4] [F#4,A4]:2 | [C#4,E4,A4]:1! [C#4,E4]:.5 [C#4,E4] [E4,A4]:2 | [D4,F#4,B4]:1! [D4,F#4]:.5 [D4,F#4] [F#4,B4]:2 | [D4,G4,B4]:3! -:1 |', 90)
    s.mel(sq, 4, a, 90, gate=.85)
    s.mel(tpt, 12, b, 90)
    s.arp(bel, 12, B, (4, 3, 2, 3, 1, 2, 3, 2), .5, 60, 74, .7)
    s.mel(sq, 20, a, 92, gate=.85, double=(tpt, 0))
    s.arp(bel, 20, A, (4, 3, 2, 3, 1, 2, 3, 2), .5, 60, 74, .7)
    s.mel(tpt, 28, b, 94, double=(sq, 0))
    s.mel(hrn, 28, b, 78, up=-12)
    s.drums(0, 40, 92, kick='X...x...X..xx...', snare='....X.......X...', hat='x.x.x.x.x.x.x.xx')
    s.drums(12, 8, 80, ride='x...x...x...x...', tamb='....x.......x...')
    s.drums(28, 8, 84, open='..x...x...x...x.')
    for b0 in (3, 11, 19, 27, 35, 39):
        s.drums(b0, 1, 94, snare='x..xx.xxx.xxxxxx', tom2='..x..x..........')
    for b0 in (0, 4, 12, 20, 28, 36):
        s.drums(b0, 1, 92, crash='X...............')
    return s


ALL = [elbow_room, table_tornado, goose_on_the_loose, midnight_arcade, boss_on_the_table, snow_day, lounge_lizard, surf_crab, ghost_elevator,
       disco_octopus, samba_de_moss, dust_and_donuts, korobeiniki, mountain_king, can_can, turkish_march, shchedryk, new_year, nightfall, neon_mile, black_lab, star_hunters,
       lanterns, mine_cart, stadium, sky_aces, last_gate,
       pixel_duel, paper_carnival, cable_town, crown_of_static, firefly_square, coupon_king, hero_in_socks]

if __name__ == '__main__':
    for f in ALL:
        q = f()
        for w in q.warn:
            print('   ', q.name, w)
        late = max(a + 0 for c in q.ev.values() for a, d, p, v in c)
        lo = min(p for c, e in q.ev.items() if c != 9 for a, d, p, v in e)
        hi = max(p for c, e in q.ev.items() if c != 9 for a, d, p, v in e)
        print('%-20s %3d bars %5.1f s  notes %5d  last %.2f of %d  range %d-%d' % (q.name, q.bars, q.seconds(), sum(map(len, q.ev.values())), late, q.beats, lo, hi))
