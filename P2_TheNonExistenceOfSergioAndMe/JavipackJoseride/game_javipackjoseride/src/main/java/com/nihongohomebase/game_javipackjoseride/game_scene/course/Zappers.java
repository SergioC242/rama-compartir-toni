package com.nihongohomebase.game_javipackjoseride.game_scene.course;

import com.nihongohomebase.engine.api.Color4_u8;
import com.nihongohomebase.engine.api.TimeInfo;
import com.nihongohomebase.engine.api.Vector2_i16;
import com.nihongohomebase.engine.api.shape.Circle3_i16;
import com.nihongohomebase.game_javipackjoseride.Game;
import com.nihongohomebase.game_javipackjoseride.game_scene.Drawable;
import com.nihongohomebase.game_javipackjoseride.game_scene.GameConstants;
import com.nihongohomebase.game_javipackjoseride.game_scene.GameSceneRun;
import com.nihongohomebase.game_javipackjoseride.game_scene.GameSceneRunInfinite;
import com.nihongohomebase.game_javipackjoseride.game_scene.drawable.DrawingParameters;
import com.nihongohomebase.game_javipackjoseride.game_scene.run_scripted.descriptor.CoursePartZapperDescriptor;

import java.util.List;
import java.util.Random;

public class Zappers {
    static final int MAX_ZAPPERS = 2;
    static public class Zapper{
        boolean active = false;
        final Capsule capsule;
        final Drawable vertexCircle0;
        final Drawable vertexCircle1;
        final Drawable line;
        double angle;
        double angularSpeed;
        double rotationMidpoint;

        /** Devuelve la figura circular del primer extremo del zapper. */
        public Drawable getVertexCircle0() {return vertexCircle0;}
        /** Devuelve la figura circular del segundo extremo del zapper. */
        public Drawable getVertexCircle1() {return vertexCircle1;}
        /** Devuelve la figura lineal que conecta los extremos. */
        public Drawable getLine() {return line;}
        /** Indica si el zapper está activo en el recorrido. */
        public boolean isActive() { return active; }
        /**
         * Construye un zapper con su cápsula de colisión, colores y movimiento angular.
         *
         * @param capsule geometría y hitbox del zapper
         * @param endpointColor color de los extremos
         * @param lineColor color de la línea que une los extremos
         * @param lineStroke grosor de la línea
         * @param angularSpeed velocidad angular en radianes por segundo
         * @param rotationMidpoint proporción del segmento que define el centro de rotación
         */
        public Zapper(
                Capsule capsule,
                Color4_u8 endpointColor,
                Color4_u8 lineColor,
                byte lineStroke,
                double angularSpeed,
                double rotationMidpoint
        ){
            this.capsule = capsule;
            this.vertexCircle0 = Drawable.fromCircle(
                    new Circle3_i16(this.capsule.v0, this.capsule.radius),
                    DrawingParameters.withFill(endpointColor));
            this.vertexCircle1 = Drawable.fromCircle(
                    new Circle3_i16(this.capsule.v1, this.capsule.radius),
                    DrawingParameters.withFill(endpointColor));
            this.line = Drawable.fromLine(
                    capsule.v0, capsule.v1, DrawingParameters.withBorderAndStroke(lineColor, lineStroke)
            );
            this.angularSpeed = angularSpeed;
            this.rotationMidpoint = rotationMidpoint;

            this.angle = Math.atan2(-(capsule.v0.y - capsule.v1.y), -(capsule.v0.x - capsule.v1.x));
        }

        /**
         * Activa el zapper y coloca sus extremos en las posiciones indicadas.
         *
         * @param v0 posición del primer extremo
         * @param v1 posición del segundo extremo
         */
        public void activate(Vector2_i16 v0, Vector2_i16 v1) {
            active = true;
            capsule.v0.x = v0.x;
            capsule.v0.y = v0.y;
            capsule.v1.x = v1.x;
            capsule.v1.y = v1.y;
            //System.out.print(v0.y + " " + v1.y + " : ");
            syncCirclesRadii();
        }
        /** Desactiva el zapper y mueve sus extremos fuera de la pantalla. */
        public void deactivate() {
            active = false;
            capsule.v0.x = (short)(GameConstants.RESOLUTION.x + capsule.radius);
            capsule.v1.x = (short)(GameConstants.RESOLUTION.x + capsule.radius);
            syncCirclesRadii();
        }

        /** Sincroniza el radio de los círculos gráficos con el radio de colisión. */
        void syncCirclesRadii() {
            vertexCircle0.getCircle().radius = capsule.radius;
            vertexCircle1.getCircle().radius = capsule.radius;
        }

        /**
         * Actualiza el ángulo y el desplazamiento horizontal, y desactiva el objeto al salir.
         *
         * @param dt tiempo desde la actualización anterior, en segundos
         * @param speed velocidad horizontal del nivel
         */
        public void update(float dt, float speed) {
            //float dt = time.secondsDeltaTimeF32();
            double dTheta = angularSpeed * dt;
            angle += dTheta;

            float dx = speed * dt;
            // System.out.println("Speed zapper: "+speed);
            capsule.v0.x -= (short)dx;
            capsule.v1.x -= (short)dx;

            if(capsule.v0.x < 0 && capsule.v1.x < 0){
                deactivate();
            }
        }
        /** Sincroniza la geometría visible antes de dibujar el zapper. */
        public void prerender() {
            syncCirclesRadii();
            if (angularSpeed != 0.0) {
                setRotation(angle, rotationMidpoint);
            }
        }

        /**
         * Rota el segmento alrededor del punto fraccionario indicado entre sus extremos.
         *
         * @param radians ángulo de rotación en radianes
         * @param midpoint proporción del segmento que define el centro de rotación
         */
        public void setRotation(double radians, double midpoint) {
            int v1FromV0X = capsule.v1.x - capsule.v0.x;
            int v1FromV0Y = capsule.v1.y - capsule.v0.y;

            double midpointX = capsule.v0.x + v1FromV0X * midpoint;
            double midpointY = capsule.v0.y + v1FromV0Y * midpoint;

            double v1FromV0Length = Math.sqrt(v1FromV0X * v1FromV0X + v1FromV0Y * v1FromV0Y);
            double v0FromMidpointLength = v1FromV0Length * midpoint;
            double v1FromMidpointLength = v1FromV0Length - v0FromMidpointLength;

            double cos = Math.cos(radians);
            double sin = Math.sin(radians);

            double v0X = cos * v0FromMidpointLength;
            double v0Y = sin * v0FromMidpointLength;
            double v1X = -cos * v1FromMidpointLength;
            double v1Y = -sin * v1FromMidpointLength;

            capsule.v0.reset((short)(v0X + midpointX), (short)(v0Y + midpointY));
            capsule.v1.reset((short)(v1X + midpointX), (short)(v1Y + midpointY));
        }

        /**
         * Añade la línea y los círculos de los extremos a la lista de dibujo.
         *
         * @param list lista a la que se añaden las figuras
         * @param <T> tipo de lista que contiene elementos dibujables
         */
        public <T extends List<Drawable>> void appendToDrawList(T list) {
            list.add(line);
            list.add(vertexCircle0);
            list.add(vertexCircle1);
        }

        /**
         * Reconfigura geometría, movimiento, colores y estado activo desde un descriptor.
         *
         * @param descriptor configuración del zapper
         * @param centreX coordenada horizontal del centro del zapper
         * @param active indica si el zapper debe quedar activo
         */
        public void reset(CoursePartZapperDescriptor descriptor, short centreX, boolean active) {
            this.angle = descriptor.startAngle;
            this.angularSpeed = descriptor.angularSpeed;
            this.rotationMidpoint = descriptor.rotationMidpoint;
            this.active = active;

            short halfLength = (short)(descriptor.length / 2);
            capsule.v0.reset(
                    (short)(centreX - halfLength),
                    descriptor.spawnPositionY
            );
            capsule.v1.reset(
                    (short)(centreX + halfLength),
                    descriptor.spawnPositionY
            );
            capsule.radius = descriptor.radius;

            line.drawing.borderColor.copyFrom(descriptor.lineColor);
            vertexCircle0.drawing.fillColor.copyFrom(descriptor.endpointsColor);
            vertexCircle1.drawing.fillColor.copyFrom(descriptor.endpointsColor);
            syncCirclesRadii();
            setRotation(this.angle, this.rotationMidpoint);
        }

        /**
         * Indica si la cápsula del zapper colisiona con el jugador.
         *
         * @param player círculo de colisión del jugador
         * @return {@code true} si las hitboxes se solapan
         */
        public boolean collides(Circle3_i16 player) {
            return capsule.distanceCircle(player) <= 0.0;
        }
    }

    final GameSceneRun game;
    final Zappers.Zapper[] zappers = new Zappers.Zapper[MAX_ZAPPERS];
    final Random random = new Random();
    float timeSinceNew = 0;
    float timeBetweenSpawns = 0;

    /**
     * Crea el grupo fijo de zappers reutilizables asociado al nivel.
     *
     * @param game escena que proporciona la velocidad actual del nivel
     */
    public Zappers(GameSceneRun game) {
        this.game = game;
        for (int i = 0; i < MAX_ZAPPERS; i++) {

            zappers[i] = new Zappers.Zapper(new Capsule(
                    new Vector2_i16(GameConstants.RESOLUTION.x+50,GameConstants.RESOLUTION.y+50),
                    new Vector2_i16(GameConstants.RESOLUTION.x+50,GameConstants.RESOLUTION.y+50),
                    (short)50
                    ),
                    Color4_u8.createFrom(GameConstants.GAME_ZAPPER_ENDPOINT_COLOR),
                    Color4_u8.createFrom(GameConstants.GAME_ZAPPER_LINE_COLOR),
                    (byte)24,
                    /*(Math.PI * 2) / 8.0*/0,
                    0.75/*,
                    (short)(-200)*/
            );
            zappers[i].deactivate();
        }
    }

    /**
     * Actualiza los zappers activos y genera uno nuevo cuando hay espacio y toca.
     *
     * @param dt tiempo desde la actualización anterior, en segundos
     */
    public void update(float dt) {
        for (Zappers.Zapper zapper : zappers) {
            if (zapper.active) zapper.update(dt, game.getLevelSpeed());
        }

        timeSinceNew += dt;
        //System.out.print(" "+timeSinceNew);
        if(freeCount() != 0 && timeSinceNew >= timeBetweenSpawns){
            Zapper zapper = freeZapper();

            int x0 = 2650;///random.nextInt(2450);
            int y0 = random.nextInt(900) + 50;
            int x1 = random.nextInt(600);
            int y1 = random.nextInt(600);
            int yDir = random.nextInt(2);
            if (yDir == 0) y1 = y1 * -1;
            int yEnd = Math.max(0, Math.min(GameConstants.RESOLUTION.y, y0 + y1));
            //System.out.print(y0 + " " + (y1 + y0) + " : ");
            zapper.activate(new Vector2_i16(x0,y0),new Vector2_i16(x0 + x1,yEnd));

            timeBetweenSpawns = random.nextInt(5);
            timeSinceNew = 0;
        }
    }
    /** Prepara la geometría de todos los zappers activos para dibujarlos. */
    public void prerender() {
        for (Zappers.Zapper zapper : zappers) {
            if (zapper.active) zapper.prerender();
        }
    }
    /** Cuenta cuántos zappers del grupo están inactivos. */
    private int freeCount() {
        int z = 0;
        for (Zappers.Zapper zapper : zappers) if (!zapper.active) z++;
        return z;
    }

    /** Devuelve el primer zapper inactivo disponible, o {@code null} si no hay. */
    private Zappers.Zapper freeZapper() {
        for (Zappers.Zapper zapper : zappers) if (!zapper.active) return zapper;
        return null;
    }

    /**
     * Devuelve el zapper almacenado en el índice indicado.
     *
     * @param i índice del zapper en el grupo
     * @return zapper almacenado en esa posición
     */
    public Zapper getZapper(int i) { return zappers[i]; }

    /**
     * Devuelve si colisiona con algun zapper.
     *
     * @param player circulo de collision del jugador
     * @return boolean Si ha colisionado
     */
    public boolean getCollision(Circle3_i16 player) {
        for(Zapper z : zappers) {
            if(z.capsule.distanceCircle(player) <= 0.0) {
                return true;
            }
        }
        return false;
    }
    /** Devuelve el número máximo de zappers del grupo. */
    public int count() { return MAX_ZAPPERS; }
}
